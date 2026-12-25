; Bộ cài Nhịp Ngày. dong-goi.mjs truyền PhienBan, NguonApp, ThuMucRa.
#define Ten "Nhịp Ngày"

[Setup]
AppId={{7B2C7A52-6C1D-4E0B-9C55-3B1D0E7F4A26}
AppName={#Ten}
AppVersion={#PhienBan}
AppVerName={#Ten} {#PhienBan}
AppPublisher=Nhip Ngay
VersionInfoVersion={#PhienBan}
VersionInfoProductName=Nhip Ngay
PrivilegesRequired=lowest
DefaultDirName={localappdata}\Programs\NhipNgay
; thư mục cố định: bản mới được phép xóa sạch thư mục này
DisableDirPage=yes
DisableProgramGroupPage=yes
OutputDir={#ThuMucRa}
OutputBaseFilename=NhipNgay-Setup-{#PhienBan}
SetupIconFile=bieu-tuong.ico
UninstallDisplayIcon={app}\NhipNgay.exe
UninstallDisplayName={#Ten}
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
MinVersion=10.0.19041
Compression=lzma2/max
SolidCompression=yes
LZMAUseSeparateProcess=yes
WizardStyle=modern
CloseApplications=no
ShowLanguageDialog=no

[Languages]
Name: "vi"; MessagesFile: "compiler:Default.isl,TiengViet.isl"

[Tasks]
Name: "bieutuong"; Description: "Tạo biểu tượng ngoài màn hình"
Name: "xoadulieu"; Description: "Xóa cả cài đặt, lịch và báo thức cũ (không lấy lại được)"; Flags: unchecked; Check: CoDuLieuCu

[Files]
Source: "{#NguonApp}\*"; DestDir: "{app}"; Flags: recursesubdirs createallsubdirs ignoreversion
Source: "Khoi-phuc-Windows.bat"; DestDir: "{app}"; Flags: ignoreversion
Source: "Khoi-phuc-Windows.ps1"; DestDir: "{app}"; Flags: ignoreversion

[InstallDelete]
Type: filesandordirs; Name: "{localappdata}\NhipNgay\tam"
Type: filesandordirs; Name: "{userappdata}\NhipNgay"; Tasks: xoadulieu

[Icons]
Name: "{autoprograms}\Nhịp Ngày"; Filename: "{app}\NhipNgay.exe"
Name: "{autoprograms}\Nhịp Ngày - Trả lại giao diện Windows"; Filename: "{app}\Khoi-phuc-Windows.bat"; IconFilename: "{app}\NhipNgay.exe"
Name: "{autodesktop}\Nhịp Ngày"; Filename: "{app}\NhipNgay.exe"; Tasks: bieutuong

[Run]
Filename: "{app}\NhipNgay.exe"; Description: "Mở Nhịp Ngày ngay"; Flags: nowait postinstall skipifsilent
Filename: "{app}\NhipNgay.exe"; Flags: nowait; Check: CaiImLang

[UninstallDelete]
Type: filesandordirs; Name: "{app}"
Type: filesandordirs; Name: "{localappdata}\NhipNgay"

[Code]
function CoDuLieuCu: Boolean;
begin
  Result := DirExists(ExpandConstant('{userappdata}\NhipNgay'));
end;

function CaiImLang: Boolean;
begin
  Result := WizardSilent and (ExpandConstant('{param:KHONGMO|0}') = '0');
end;

{ Bản đang chạy phải tự tắt: chỉ nó mới biết trả lại thanh tác vụ và hình nền. }
function PrepareToInstall(var NeedsRestart: Boolean): String;
var
  Ma: Integer;
  Exe: String;
begin
  Result := '';
  Exe := ExpandConstant('{app}\NhipNgay.exe');
  if FileExists(Exe) then
  begin
    if not Exec(Exe, '--tat', '', SW_HIDE, ewWaitUntilTerminated, Ma) or (Ma <> 0) then
      Result := 'Nhịp Ngày đang chạy và chưa tắt được. Hãy thoát Nhịp Ngày rồi cài lại.'
    else
      Sleep(1500);
  end;
end;

{ Xóa mọi thứ của bản cũ, kể cả tệp bản mới không còn dùng. Giữ lại trình gỡ cài đặt. }
procedure XoaBanCu;
var
  T: TFindRec;
  Goc: String;
begin
  Goc := ExpandConstant('{app}');
  if FindFirst(Goc + '\*', T) then
  try
    repeat
      if (T.Name <> '.') and (T.Name <> '..') and (Pos('unins', Lowercase(T.Name)) <> 1) then
        DelTree(Goc + '\' + T.Name, T.Attributes and FILE_ATTRIBUTE_DIRECTORY <> 0, True, True);
    until not FindNext(T);
  finally
    FindClose(T);
  end;
end;

procedure CurStepChanged(CurStep: TSetupStep);
begin
  if (CurStep = ssInstall) and DirExists(ExpandConstant('{app}')) then
    XoaBanCu;
end;

procedure CurUninstallStepChanged(CurUninstallStep: TUninstallStep);
var
  Ma: Integer;
begin
  if CurUninstallStep = usUninstall then
  begin
    Exec(ExpandConstant('{app}\NhipNgay.exe'), '--go-bo', '', SW_HIDE, ewWaitUntilTerminated, Ma);
    Sleep(1500);
  end;
  if (CurUninstallStep = usPostUninstall) and DirExists(ExpandConstant('{userappdata}\NhipNgay')) then
    if SuppressibleMsgBox('Xóa luôn lịch, báo thức và cài đặt của bạn?' + #13#10 + 'Chọn Không để giữ lại cho lần cài sau.', mbConfirmation, MB_YESNO or MB_DEFBUTTON2, IDNO) = IDYES then
      DelTree(ExpandConstant('{userappdata}\NhipNgay'), True, True, True);
end;
