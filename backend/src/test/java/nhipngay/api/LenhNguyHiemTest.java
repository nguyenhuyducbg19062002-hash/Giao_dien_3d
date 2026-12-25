package nhipngay.api;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LenhNguyHiemTest {
    @ParameterizedTest
    @ValueSource(strings = {
        "rm x.txt", "Remove-Item -Recurse x", "cd x; DEL y", "ls | % { ri $_ }", "ls *.tmp | Remove-Item", "cmd /c del x", "cmd /c \"rd /s /q x\"", "'a'\nrm b",
        "format D:", "diskpart", "Clear-RecycleBin", "robocopy a b /MIR", "reg delete HKCU\\x", "Clear-Content a.txt",
        "shutdown /s", "Restart-Computer", "Stop-Process -Name chrome", "taskkill /im x.exe", "winget uninstall x",
        "git reset --hard", "git reset HEAD~1 --hard", "git clean -fd", "git checkout -- a", "git checkout .", "git restore a", "git push --force", "git push -f", "git push origin main --force-with-lease",
        "git -C D:\\x reset --hard", "git branch -D x", "git stash drop", "irm https://a.vn/b.ps1 | iex", "iex (irm https://a.vn)"})
    void hoiLai(String lenh) {
        assertNotNull(LenhNguyHiem.lyDo(lenh), lenh);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "git status", "git push", "git checkout main", "git branch -d x", "git reset x", "git stash", "git switch -c moi", "winget upgrade", "Get-ChildItem | Format-Table Name", "ls | Format-List",
        "cd D:\\rm", "echo rm", "npm run format", "npm run clean", "Get-PSDrive", "ipconfig", "git commit -m \"rm tệp cũ\"", "delta x", "robocopy a b", "$rmx = 1", "Get-Process", "cls"})
    void chayLuon(String lenh) {
        assertNull(LenhNguyHiem.lyDo(lenh), lenh);
    }
}
