param(
    [string]$BaseUrl = 'http://127.0.0.1:8011/api'
)

$ErrorActionPreference = 'Stop'

$baseUrl = $BaseUrl.TrimEnd('/')
$reportPath = Join-Path (Resolve-Path '.').Path 'api-test-report.md'
$results = New-Object System.Collections.Generic.List[Object]

function Add-Result($name, $status, $detail) {
    $results.Add([PSCustomObject]@{ Name = $name; Status = $status; Detail = $detail }) | Out-Null
}

function Invoke-Api {
    param(
        [string]$Method,
        [string]$Path,
        $Body = $null,
        [string]$Token = $null,
        [string]$OutFile = $null
    )

    $headers = @{}
    if ($Token) { $headers['Authorization'] = "Bearer $Token" }
    $uri = if ($Path.StartsWith('http')) { $Path } else { "$baseUrl$Path" }

    if ($OutFile) {
        Invoke-WebRequest -Uri $uri -Method $Method -Headers $headers -OutFile $OutFile | Out-Null
        return $true
    }

    if ($Body -ne $null) {
        return Invoke-RestMethod -Uri $uri -Method $Method -Headers $headers -ContentType 'application/json' -Body ($Body | ConvertTo-Json -Depth 10)
    }

    return Invoke-RestMethod -Uri $uri -Method $Method -Headers $headers
}

function Assert-Code($name, $response) {
    if ($response.code -eq 200) {
        Add-Result $name 'PASS' 'code=200'
        return $true
    }

    Add-Result $name 'FAIL' ("code={0}; message={1}" -f $response.code, $response.message)
    return $false
}

function Run-Test($name, [scriptblock]$block) {
    try {
        & $block
    } catch {
        Add-Result $name 'FAIL' ($_.Exception.Message -replace "`r?`n", ' ')
    }
}

$ts = Get-Date -Format 'yyyyMMddHHmmss'
$regUser = "reg$ts"
$adminNewUser = "user$ts"
$buildingCode = "T$($ts.Substring($ts.Length - 4))"

$adminLogin = $null
$staffLogin = $null
$ownerLogin = $null
$regLogin = $null

Run-Test 'Auth-AdminLogin' {
    $script:adminLogin = Invoke-Api -Method Post -Path '/auth/login' -Body @{ username = 'admin'; password = 'admin123' }
    Assert-Code 'Auth-AdminLogin' $adminLogin | Out-Null
}
Run-Test 'Auth-StaffLogin' {
    $script:staffLogin = Invoke-Api -Method Post -Path '/auth/login' -Body @{ username = 'staff1'; password = '123456' }
    Assert-Code 'Auth-StaffLogin' $staffLogin | Out-Null
}
Run-Test 'Auth-OwnerLogin' {
    $script:ownerLogin = Invoke-Api -Method Post -Path '/auth/login' -Body @{ username = '1-101'; password = '123456' }
    Assert-Code 'Auth-OwnerLogin' $ownerLogin | Out-Null
}
Run-Test 'Auth-Register' {
    $res = Invoke-Api -Method Post -Path '/auth/register' -Body @{ username = $regUser; password = '123456'; realName = 'Register Test User'; phone = "139$($ts.Substring($ts.Length - 8))"; email = "$regUser@test.local"; gender = 1 }
    Assert-Code 'Auth-Register' $res | Out-Null
}
Run-Test 'Auth-RegisteredUserLogin' {
    $script:regLogin = Invoke-Api -Method Post -Path '/auth/login' -Body @{ username = $regUser; password = '123456' }
    Assert-Code 'Auth-RegisteredUserLogin' $regLogin | Out-Null
}
Run-Test 'Auth-Info' {
    $res = Invoke-Api -Method Get -Path '/auth/info' -Token $regLogin.data.token
    if ((Assert-Code 'Auth-Info' $res) -and $res.data.username -eq $regUser) {
        Add-Result 'Auth-Info-Assert' 'PASS' $res.data.username
    } else {
        Add-Result 'Auth-Info-Assert' 'FAIL' 'username mismatch'
    }
}
Run-Test 'Auth-ChangePassword' {
    $res = Invoke-Api -Method Put -Path '/auth/password' -Token $regLogin.data.token -Body @{ oldPassword = '123456'; newPassword = '1234567' }
    Assert-Code 'Auth-ChangePassword' $res | Out-Null
}
Run-Test 'Auth-LoginAfterPasswordChange' {
    $res = Invoke-Api -Method Post -Path '/auth/login' -Body @{ username = $regUser; password = '1234567' }
    Assert-Code 'Auth-LoginAfterPasswordChange' $res | Out-Null
}

$adminToken = $adminLogin.data.token
$staffToken = $staffLogin.data.token
$ownerToken = $ownerLogin.data.token

$buildingId = $null
Run-Test 'Building-List' {
    $res = Invoke-Api -Method Get -Path '/building/list?pageNum=1&pageSize=10' -Token $adminToken
    Assert-Code 'Building-List' $res | Out-Null
}
Run-Test 'Building-All' {
    $res = Invoke-Api -Method Get -Path '/building/all' -Token $adminToken
    Assert-Code 'Building-All' $res | Out-Null
}
Run-Test 'Building-Create' {
    $res = Invoke-Api -Method Post -Path '/building' -Token $adminToken -Body @{ buildingName = 'Test Building'; buildingCode = $buildingCode; totalFloors = 12; totalUnits = 2; address = 'Test Address'; description = 'API test building' }
    if (Assert-Code 'Building-Create' $res) { $script:buildingId = $res.data.id }
}
Run-Test 'Building-GetById' {
    $res = Invoke-Api -Method Get -Path "/building/$buildingId" -Token $adminToken
    Assert-Code 'Building-GetById' $res | Out-Null
}
Run-Test 'Building-Update' {
    $res = Invoke-Api -Method Put -Path "/building/$buildingId" -Token $adminToken -Body @{ buildingName = 'Test Building Updated'; buildingCode = $buildingCode; totalFloors = 15; totalUnits = 3; address = 'Updated Address'; description = 'Updated description' }
    Assert-Code 'Building-Update' $res | Out-Null
}

$userId = $null
Run-Test 'User-List' {
    $res = Invoke-Api -Method Get -Path '/user/list?pageNum=1&pageSize=10' -Token $adminToken
    Assert-Code 'User-List' $res | Out-Null
}
Run-Test 'User-FilterByBuilding' {
    $res = Invoke-Api -Method Get -Path '/user/list?pageNum=1&pageSize=10&buildingId=1' -Token $adminToken
    Assert-Code 'User-FilterByBuilding' $res | Out-Null
}
Run-Test 'User-Create' {
    $res = Invoke-Api -Method Post -Path '/user' -Token $adminToken -Body @{ username = $adminNewUser; password = '123456'; realName = 'Backend Test User'; phone = "137$($ts.Substring($ts.Length - 8))"; email = "$adminNewUser@test.local"; gender = 1; status = 1; roleId = 3 }
    if (Assert-Code 'User-Create' $res) { $script:userId = $res.data.id }
}
Run-Test 'User-GetById' {
    $res = Invoke-Api -Method Get -Path "/user/$userId" -Token $adminToken
    Assert-Code 'User-GetById' $res | Out-Null
}
Run-Test 'User-Update' {
    $res = Invoke-Api -Method Put -Path "/user/$userId" -Token $adminToken -Body @{ username = $adminNewUser; realName = 'Backend Test User Updated'; phone = "137$($ts.Substring($ts.Length - 8))"; email = "$adminNewUser-up@test.local"; gender = 0; status = 1; roleId = 3 }
    Assert-Code 'User-Update' $res | Out-Null
}

$houseId = $null
Run-Test 'House-List' {
    $res = Invoke-Api -Method Get -Path '/house/list?pageNum=1&pageSize=10' -Token $adminToken
    Assert-Code 'House-List' $res | Out-Null
}
Run-Test 'House-Create' {
    $res = Invoke-Api -Method Post -Path '/house' -Token $adminToken -Body @{ buildingId = $buildingId; unitNumber = '1A'; roomNumber = '301'; floor = 3; area = 88.6; houseType = 'Two Bedroom'; status = 0 }
    if (Assert-Code 'House-Create' $res) { $script:houseId = $res.data.id }
}
Run-Test 'House-GetById' {
    $res = Invoke-Api -Method Get -Path "/house/$houseId" -Token $adminToken
    Assert-Code 'House-GetById' $res | Out-Null
}
Run-Test 'House-Update' {
    $res = Invoke-Api -Method Put -Path "/house/$houseId" -Token $adminToken -Body @{ buildingId = $buildingId; unitNumber = '1A'; roomNumber = '302'; floor = 3; area = 90.1; houseType = 'Three Bedroom'; status = 0 }
    Assert-Code 'House-Update' $res | Out-Null
}
Run-Test 'House-BindOwner' {
    $res = Invoke-Api -Method Put -Path "/house/$houseId/bindOwner" -Token $adminToken -Body @{ ownerId = $userId }
    Assert-Code 'House-BindOwner' $res | Out-Null
}

$noticeId = $null
Run-Test 'Notice-List' {
    $res = Invoke-Api -Method Get -Path '/notice/list?pageNum=1&pageSize=10' -Token $adminToken
    Assert-Code 'Notice-List' $res | Out-Null
}
Run-Test 'Notice-Create' {
    $res = Invoke-Api -Method Post -Path '/notice' -Token $adminToken -Body @{ title = 'API Test Notice'; content = 'Notice content for API testing'; type = 1 }
    if (Assert-Code 'Notice-Create' $res) { $script:noticeId = $res.data.id }
}
Run-Test 'Notice-GetById' {
    $res = Invoke-Api -Method Get -Path "/notice/$noticeId" -Token $adminToken
    Assert-Code 'Notice-GetById' $res | Out-Null
}
Run-Test 'Notice-Update' {
    $res = Invoke-Api -Method Put -Path "/notice/$noticeId" -Token $adminToken -Body @{ title = 'API Test Notice Updated'; content = 'Updated notice content'; type = 2; status = 0; isTop = 0 }
    Assert-Code 'Notice-Update' $res | Out-Null
}
Run-Test 'Notice-UpdateStatus' {
    $res = Invoke-Api -Method Put -Path "/notice/$noticeId/status" -Token $adminToken -Body @{ status = 1 }
    Assert-Code 'Notice-UpdateStatus' $res | Out-Null
}
Run-Test 'Notice-ToggleTop' {
    $res = Invoke-Api -Method Put -Path "/notice/$noticeId/top" -Token $adminToken
    Assert-Code 'Notice-ToggleTop' $res | Out-Null
}
Run-Test 'Notice-MarkRead' {
    $res = Invoke-Api -Method Post -Path "/notice/$noticeId/read" -Token $ownerToken
    Assert-Code 'Notice-MarkRead' $res | Out-Null
}
Run-Test 'Notice-UnreadCount' {
    $res = Invoke-Api -Method Get -Path '/notice/unread/count' -Token $ownerToken
    Assert-Code 'Notice-UnreadCount' $res | Out-Null
}

$repairCompleteId = $null
$repairCancelId = $null
Run-Test 'Repair-List' {
    $res = Invoke-Api -Method Get -Path '/repair/list?pageNum=1&pageSize=10' -Token $staffToken
    Assert-Code 'Repair-List' $res | Out-Null
}
Run-Test 'Repair-Create-CompleteFlow' {
    $res = Invoke-Api -Method Post -Path '/repair' -Token $ownerToken -Body @{ type = 2; title = 'Repair Complete Flow'; description = 'Automated repair test'; houseId = 1 }
    if (Assert-Code 'Repair-Create-CompleteFlow' $res) { $script:repairCompleteId = $res.data.id }
}
Run-Test 'Repair-MyList' {
    $res = Invoke-Api -Method Get -Path '/repair/my?pageNum=1&pageSize=10' -Token $ownerToken
    Assert-Code 'Repair-MyList' $res | Out-Null
}
Run-Test 'Repair-GetById' {
    $res = Invoke-Api -Method Get -Path "/repair/$repairCompleteId" -Token $staffToken
    Assert-Code 'Repair-GetById' $res | Out-Null
}
Run-Test 'Repair-Assign' {
    $res = Invoke-Api -Method Put -Path "/repair/$repairCompleteId/assign" -Token $staffToken -Body @{ handlerId = 2 }
    Assert-Code 'Repair-Assign' $res | Out-Null
}
Run-Test 'Repair-Complete' {
    $res = Invoke-Api -Method Put -Path "/repair/$repairCompleteId/complete" -Token $staffToken -Body @{ feedback = 'Repair completed by automated test' }
    Assert-Code 'Repair-Complete' $res | Out-Null
}
Run-Test 'Repair-Rate' {
    $res = Invoke-Api -Method Put -Path "/repair/$repairCompleteId/rating" -Token $ownerToken -Body @{ rating = 5; ratingComment = 'Repair rating test passed' }
    Assert-Code 'Repair-Rate' $res | Out-Null
}
Run-Test 'Repair-Create-CancelFlow' {
    $res = Invoke-Api -Method Post -Path '/repair' -Token $ownerToken -Body @{ type = 3; title = 'Repair Cancel Flow'; description = 'Automated repair cancel test'; houseId = 1 }
    if (Assert-Code 'Repair-Create-CancelFlow' $res) { $script:repairCancelId = $res.data.id }
}
Run-Test 'Repair-Cancel' {
    $res = Invoke-Api -Method Put -Path "/repair/$repairCancelId/cancel" -Token $ownerToken
    Assert-Code 'Repair-Cancel' $res | Out-Null
}

$complaintHandledId = $null
$complaintClosedId = $null
Run-Test 'Complaint-List' {
    $res = Invoke-Api -Method Get -Path '/complaint/list?pageNum=1&pageSize=10' -Token $staffToken
    Assert-Code 'Complaint-List' $res | Out-Null
}
Run-Test 'Complaint-Create-HandleFlow' {
    $res = Invoke-Api -Method Post -Path '/complaint' -Token $ownerToken -Body @{ type = 1; title = 'Complaint Handle Flow'; content = 'Automated complaint test'; houseId = 1 }
    if (Assert-Code 'Complaint-Create-HandleFlow' $res) { $script:complaintHandledId = $res.data.id }
}
Run-Test 'Complaint-MyList' {
    $res = Invoke-Api -Method Get -Path '/complaint/my?pageNum=1&pageSize=10' -Token $ownerToken
    Assert-Code 'Complaint-MyList' $res | Out-Null
}
Run-Test 'Complaint-GetById' {
    $res = Invoke-Api -Method Get -Path "/complaint/$complaintHandledId" -Token $staffToken
    Assert-Code 'Complaint-GetById' $res | Out-Null
}
Run-Test 'Complaint-Accept' {
    $res = Invoke-Api -Method Put -Path "/complaint/$complaintHandledId/accept" -Token $staffToken
    Assert-Code 'Complaint-Accept' $res | Out-Null
}
Run-Test 'Complaint-Handle' {
    $res = Invoke-Api -Method Put -Path "/complaint/$complaintHandledId/handle" -Token $staffToken -Body @{ handleResult = 'Complaint handled by automated test' }
    Assert-Code 'Complaint-Handle' $res | Out-Null
}
Run-Test 'Complaint-Rate' {
    $res = Invoke-Api -Method Put -Path "/complaint/$complaintHandledId/rating" -Token $ownerToken -Body @{ rating = 5; ratingComment = 'Complaint rating test passed' }
    Assert-Code 'Complaint-Rate' $res | Out-Null
}
Run-Test 'Complaint-Create-CloseFlow' {
    $res = Invoke-Api -Method Post -Path '/complaint' -Token $ownerToken -Body @{ type = 2; title = 'Complaint Close Flow'; content = 'Automated complaint close test'; houseId = 1 }
    if (Assert-Code 'Complaint-Create-CloseFlow' $res) { $script:complaintClosedId = $res.data.id }
}
Run-Test 'Complaint-Close' {
    $res = Invoke-Api -Method Put -Path "/complaint/$complaintClosedId/close" -Token $staffToken
    Assert-Code 'Complaint-Close' $res | Out-Null
}

$feeTypeId = $null
$feeBillId = $null
$exportFile = Join-Path (Resolve-Path '.').Path 'tmp-fee-export.xlsx'
Run-Test 'FeeType-List' {
    $res = Invoke-Api -Method Get -Path '/fee/feeType/list' -Token $adminToken
    Assert-Code 'FeeType-List' $res | Out-Null
}
Run-Test 'FeeType-Create' {
    $res = Invoke-Api -Method Post -Path '/fee/feeType' -Token $adminToken -Body @{ typeName = 'Test Fee Type'; typeCode = "TEST$($ts.Substring($ts.Length - 4))"; unitPrice = 9.99; unit = 'item'; description = 'API test fee type' }
    if (Assert-Code 'FeeType-Create' $res) { $script:feeTypeId = $res.data.id }
}
Run-Test 'Fee-List' {
    $res = Invoke-Api -Method Get -Path '/fee/list?pageNum=1&pageSize=10' -Token $adminToken
    Assert-Code 'Fee-List' $res | Out-Null
}
Run-Test 'Fee-Generate' {
    $res = Invoke-Api -Method Post -Path '/fee/generate' -Token $adminToken -Body @{ houseId = 1; userId = 4; feeTypeId = 1; billMonth = '2026-05'; amount = 300.50 }
    if (Assert-Code 'Fee-Generate' $res) { $script:feeBillId = $res.data.id }
}
Run-Test 'Fee-GetById' {
    $res = Invoke-Api -Method Get -Path "/fee/$feeBillId" -Token $adminToken
    Assert-Code 'Fee-GetById' $res | Out-Null
}
Run-Test 'Fee-Pay' {
    $res = Invoke-Api -Method Put -Path "/fee/$feeBillId/pay" -Token $ownerToken -Body @{ paidAmount = 300.50; payMethod = 'WeChat' }
    Assert-Code 'Fee-Pay' $res | Out-Null
}
Run-Test 'Fee-MyBills' {
    $res = Invoke-Api -Method Get -Path '/fee/my?pageNum=1&pageSize=10' -Token $ownerToken
    Assert-Code 'Fee-MyBills' $res | Out-Null
}
Run-Test 'Fee-Arrears' {
    $res = Invoke-Api -Method Get -Path '/fee/arrears' -Token $adminToken
    Assert-Code 'Fee-Arrears' $res | Out-Null
}
Run-Test 'Fee-Export' {
    $ok = Invoke-Api -Method Get -Path '/fee/export' -Token $adminToken -OutFile $exportFile
    if ($ok -and (Test-Path $exportFile) -and ((Get-Item $exportFile).Length -gt 0)) {
        Add-Result 'Fee-Export' 'PASS' ((Get-Item $exportFile).Length.ToString())
    } else {
        Add-Result 'Fee-Export' 'FAIL' 'export file is empty'
    }
}

$parkingRentId = $null
$parkingSellId = $null
Run-Test 'Parking-List' {
    $res = Invoke-Api -Method Get -Path '/parking/list?pageNum=1&pageSize=10' -Token $adminToken
    Assert-Code 'Parking-List' $res | Out-Null
}
Run-Test 'Parking-Create-RentFlow' {
    $res = Invoke-Api -Method Post -Path '/parking' -Token $adminToken -Body @{ parkingNo = "TR$($ts.Substring($ts.Length - 4))"; area = 'Test Area'; type = 1; price = 100000; rentPrice = 300 }
    if (Assert-Code 'Parking-Create-RentFlow' $res) { $script:parkingRentId = $res.data.id }
}
Run-Test 'Parking-GetById' {
    $res = Invoke-Api -Method Get -Path "/parking/$parkingRentId" -Token $adminToken
    Assert-Code 'Parking-GetById' $res | Out-Null
}
Run-Test 'Parking-Update' {
    $res = Invoke-Api -Method Put -Path "/parking/$parkingRentId" -Token $adminToken -Body @{ parkingNo = "TR$($ts.Substring($ts.Length - 4))"; area = 'Test Area Updated'; type = 1; status = 0; price = 110000; rentPrice = 320 }
    Assert-Code 'Parking-Update' $res | Out-Null
}
Run-Test 'Parking-Rent' {
    $res = Invoke-Api -Method Put -Path "/parking/$parkingRentId/rent" -Token $adminToken -Body @{ ownerId = 4; carNumber = 'MINA90001'; startDate = '2026-04-17'; endDate = '2026-12-31' }
    Assert-Code 'Parking-Rent' $res | Out-Null
}
Run-Test 'Parking-Return' {
    $res = Invoke-Api -Method Put -Path "/parking/$parkingRentId/return" -Token $adminToken
    Assert-Code 'Parking-Return' $res | Out-Null
}
Run-Test 'Parking-Create-SellFlow' {
    $res = Invoke-Api -Method Post -Path '/parking' -Token $adminToken -Body @{ parkingNo = "TS$($ts.Substring($ts.Length - 4))"; area = 'Test Area'; type = 2; price = 150000; rentPrice = 380 }
    if (Assert-Code 'Parking-Create-SellFlow' $res) { $script:parkingSellId = $res.data.id }
}
Run-Test 'Parking-Sell' {
    $res = Invoke-Api -Method Put -Path "/parking/$parkingSellId/sell" -Token $adminToken -Body @{ ownerId = 4; carNumber = 'MINA90002' }
    Assert-Code 'Parking-Sell' $res | Out-Null
}
Run-Test 'Parking-Delete-RentFlow' {
    $res = Invoke-Api -Method Delete -Path "/parking/$parkingRentId" -Token $adminToken
    Assert-Code 'Parking-Delete-RentFlow' $res | Out-Null
}
Run-Test 'Parking-Delete-SellFlow' {
    $res = Invoke-Api -Method Delete -Path "/parking/$parkingSellId" -Token $adminToken
    Assert-Code 'Parking-Delete-SellFlow' $res | Out-Null
}

$visitorApproveId = $null
$visitorRejectId = $null
$visitorCheckinId = $null
$visitorCancelId = $null
Run-Test 'Visitor-List' {
    $res = Invoke-Api -Method Get -Path '/visitor/list?pageNum=1&pageSize=10' -Token $adminToken
    Assert-Code 'Visitor-List' $res | Out-Null
}
Run-Test 'Visitor-Reserve-ApproveFlow' {
    $res = Invoke-Api -Method Post -Path '/visitor/reserve' -Token $ownerToken -Body @{ visitorName = 'Approve Visitor'; phone = '13911110001'; houseId = 1; visitReason = 'approve flow'; visitTime = '2026-04-18T10:00:00' }
    if (Assert-Code 'Visitor-Reserve-ApproveFlow' $res) { $script:visitorApproveId = $res.data.id }
}
Run-Test 'Visitor-GetById' {
    $res = Invoke-Api -Method Get -Path "/visitor/$visitorApproveId" -Token $ownerToken
    Assert-Code 'Visitor-GetById' $res | Out-Null
}
Run-Test 'Visitor-MyHouse' {
    $res = Invoke-Api -Method Get -Path '/visitor/my-house?pageNum=1&pageSize=10' -Token $ownerToken
    Assert-Code 'Visitor-MyHouse' $res | Out-Null
}
Run-Test 'Visitor-Approve' {
    $res = Invoke-Api -Method Put -Path "/visitor/$visitorApproveId/approve" -Token $ownerToken
    Assert-Code 'Visitor-Approve' $res | Out-Null
}
Run-Test 'Visitor-Reserve-RejectFlow' {
    $res = Invoke-Api -Method Post -Path '/visitor/reserve' -Token $ownerToken -Body @{ visitorName = 'Reject Visitor'; phone = '13911110002'; houseId = 1; visitReason = 'reject flow'; visitTime = '2026-04-18T11:00:00' }
    if (Assert-Code 'Visitor-Reserve-RejectFlow' $res) { $script:visitorRejectId = $res.data.id }
}
Run-Test 'Visitor-Reject' {
    $res = Invoke-Api -Method Put -Path "/visitor/$visitorRejectId/reject" -Token $ownerToken
    Assert-Code 'Visitor-Reject' $res | Out-Null
}
Run-Test 'Visitor-Checkin' {
    $res = Invoke-Api -Method Post -Path '/visitor/checkin' -Token $staffToken -Body @{ visitorName = 'Checkin Visitor'; phone = '13911110003'; houseId = 1; visitReason = 'checkin flow' }
    if (Assert-Code 'Visitor-Checkin' $res) { $script:visitorCheckinId = $res.data.id }
}
Run-Test 'Visitor-Checkout' {
    $res = Invoke-Api -Method Put -Path "/visitor/$visitorCheckinId/checkout" -Token $staffToken
    Assert-Code 'Visitor-Checkout' $res | Out-Null
}
Run-Test 'Visitor-Reserve-CancelFlow' {
    $res = Invoke-Api -Method Post -Path '/visitor/reserve' -Token $ownerToken -Body @{ visitorName = 'Cancel Visitor'; phone = '13911110004'; houseId = 1; visitReason = 'cancel flow'; visitTime = '2026-04-18T12:00:00' }
    if (Assert-Code 'Visitor-Reserve-CancelFlow' $res) { $script:visitorCancelId = $res.data.id }
}
Run-Test 'Visitor-Cancel' {
    $res = Invoke-Api -Method Put -Path "/visitor/$visitorCancelId/cancel" -Token $ownerToken
    Assert-Code 'Visitor-Cancel' $res | Out-Null
}

Run-Test 'Public-Notices' {
    $res = Invoke-Api -Method Get -Path '/public/notices?pageNum=1&pageSize=10'
    Assert-Code 'Public-Notices' $res | Out-Null
}
Run-Test 'Public-Repairs' {
    $res = Invoke-Api -Method Get -Path '/public/repairs?limit=5'
    Assert-Code 'Public-Repairs' $res | Out-Null
}
Run-Test 'Public-FeeSummary' {
    $res = Invoke-Api -Method Get -Path '/public/fee-summary'
    Assert-Code 'Public-FeeSummary' $res | Out-Null
}
Run-Test 'Public-Complaints' {
    $res = Invoke-Api -Method Get -Path '/public/complaints?limit=5'
    Assert-Code 'Public-Complaints' $res | Out-Null
}

Run-Test 'Statistics-Dashboard' {
    $res = Invoke-Api -Method Get -Path '/statistics/dashboard' -Token $adminToken
    Assert-Code 'Statistics-Dashboard' $res | Out-Null
}
Run-Test 'Statistics-Repair' {
    $res = Invoke-Api -Method Get -Path '/statistics/repair' -Token $adminToken
    Assert-Code 'Statistics-Repair' $res | Out-Null
}
Run-Test 'Statistics-Fee' {
    $res = Invoke-Api -Method Get -Path '/statistics/fee' -Token $adminToken
    Assert-Code 'Statistics-Fee' $res | Out-Null
}
Run-Test 'Statistics-Complaint' {
    $res = Invoke-Api -Method Get -Path '/statistics/complaint' -Token $adminToken
    Assert-Code 'Statistics-Complaint' $res | Out-Null
}
Run-Test 'Statistics-Parking' {
    $res = Invoke-Api -Method Get -Path '/statistics/parking' -Token $adminToken
    Assert-Code 'Statistics-Parking' $res | Out-Null
}

Run-Test 'Cleanup-HouseDelete' {
    $res = Invoke-Api -Method Delete -Path "/house/$houseId" -Token $adminToken
    Assert-Code 'Cleanup-HouseDelete' $res | Out-Null
}
Run-Test 'Cleanup-BuildingDelete' {
    $res = Invoke-Api -Method Delete -Path "/building/$buildingId" -Token $adminToken
    Assert-Code 'Cleanup-BuildingDelete' $res | Out-Null
}
Run-Test 'Cleanup-UserDelete' {
    $res = Invoke-Api -Method Delete -Path "/user/$userId" -Token $adminToken
    Assert-Code 'Cleanup-UserDelete' $res | Out-Null
}
Run-Test 'Cleanup-FeeTypeDelete' {
    $res = Invoke-Api -Method Delete -Path "/fee/feeType/$feeTypeId" -Token $adminToken
    Assert-Code 'Cleanup-FeeTypeDelete' $res | Out-Null
}
Run-Test 'Cleanup-NoticeDelete' {
    $res = Invoke-Api -Method Delete -Path "/notice/$noticeId" -Token $adminToken
    Assert-Code 'Cleanup-NoticeDelete' $res | Out-Null
}

$passCount = ($results | Where-Object { $_.Status -eq 'PASS' }).Count
$failCount = ($results | Where-Object { $_.Status -eq 'FAIL' }).Count

$lines = @()
$lines += '# API Test Report'
$lines += ''
$lines += "- Test time: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
$lines += "- Base URL: $baseUrl"
$lines += "- Pass count: $passCount"
$lines += "- Fail count: $failCount"
$lines += ''
$lines += '| Test | Result | Detail |'
$lines += '| --- | --- | --- |'
foreach ($item in $results) {
    $lines += "| $($item.Name) | $($item.Status) | $($item.Detail -replace '\|','/') |"
}

Set-Content -Path $reportPath -Value $lines -Encoding UTF8
Write-Output "REPORT:$reportPath"
Write-Output "PASS:$passCount"
Write-Output "FAIL:$failCount"
