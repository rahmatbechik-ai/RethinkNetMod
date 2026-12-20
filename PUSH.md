# Push ke GitHub

Repo lokal dah disediakan di folder ini dengan commit awal dan remote:

```
origin  https://github.com/rahmatbechik-ai/RethinkNetMod.git
```

## Sebelum push
Buat repo kosong di GitHub dengan nama **`RethinkNetMod`** bawah akaun **`rahmatbechik-ai`**:
https://github.com/new

(Jangan tambah README/.gitignore semasa buat repo kosong — repo lokal dah ada.)

## Push (PC ini)
Git dah dipasang. Buka PowerShell baru (supaya PATH Git aktif), kemudian:

```powershell
cd C:\Users\SHAHIRAH\RethinkNetMod
git push -u origin main
```

Kalau GitHub minta login:
- guna **GitHub Credential Manager** bila popup browser muncul, atau
- pasang GitHub CLI dan login:

```powershell
winget install --id GitHub.cli -e --source winget
gh auth login
git push -u origin main
```

## Push dari PC lain
```powershell
git clone https://github.com/rahmatbechik-ai/RethinkNetMod.git
cd RethinkNetMod
# buat perubahan
git add .
git commit -m "Update"
git push
```

## Status komit semasa
- `8ed8577` — Document GitHub repository URL
- `a352d74` — Initial RethinkNetMod scaffold: DNS+Firewall, VLESS/VMess/Xray config support
