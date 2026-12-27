# for-car 同步上游操作清单

本分支 `for-car` 是长期个人分支，保留自己的提交（车机模式、更新地址、独立 workflow），
不向 `mytv-android/myMusic` 提 PR。上游更新时按下面的流程合并，保证 `main` 和 `for-car`
都能干净同步。

## 1. 同步上游到 main（或直接合并 upstream/main）

推荐先在自己的 `main` 上同步上游，再合并进 `for-car`：

```powershell
git checkout main
git fetch upstream
git merge --ff-only upstream/main   # 只接受快进，避免 main 被污染
git push origin main
```

如果不想动 `main`，也可以直接：

```powershell
git fetch upstream
git checkout for-car
git merge upstream/main
```

## 2. 合并前冲突预检

```powershell
git merge-tree --write-tree --name-only for-car main
```

- 返回一个 tree SHA 且没有列出文件：无冲突，可以合并。
- 列出文件：有冲突，先解决再合并。

## 3. 合并进 for-car

```powershell
git checkout for-car
git merge main --no-edit
```

保持 `merge`，不要 `rebase`，这样远程已发布的 `for-car` 历史和未分叉的上游保持可追溯。

## 4. 合并后评审（必须）

```powershell
git status --short
git grep -n 'CAR-HOOK' -- app/src/main/java
git diff main..HEAD --stat
git diff --check
```

逐项确认：

- `AppNavigation.kt`：`rememberCarPlayerDockHeight`、`CarPlayerDock`、`carBack` / `leadingBack` 仍存在且位置在 `AnimatedVisibility(playerVisible)` 和 `PhoneBottomBar` 上。
- `PhoneBottomBar.kt`：`leadingBack` 参数和 `BackNavItem` 存在；不传参数时上游 4 入口不变。
- `CarPlayerDock.kt` / `CarMode.kt` / `VirtualDeviceTest.kt` 未被上游改动覆盖。
- `Window.kt` / `Theme.kt` / `Appearance.kt` / `MainActivity.kt` / `SettingsSubScreens.kt` 的 `CAR-HOOK` 和 `LayoutMode.Car` 存在。
- 无冲突标记：`git grep -n '^<<<<<<<\|^>>>>>>>' -- .` 应无结果。
- `git diff main..HEAD --name-only` 应只包含本分支自己的文件：
  - `.github/workflows/for-car.yml`
  - `ui/car/*`
  - `UpdateRepository.kt`
  - `AppNavigation.kt`、`PhoneBottomBar.kt`、`Window.kt`、`Theme.kt`、`Appearance.kt`、`MainActivity.kt`、`SettingsSubScreens.kt`
  - `VirtualDeviceTest.kt`
- TV 相关文件（`BlurPolicy.kt`、`MyMusicApp.kt`、`PlayerScreen.kt`、`TvNavRail.kt` 等）不应出现在本分支差异里。

## 5. 覆盖远程 for-car

```powershell
git ls-remote origin refs/heads/for-car
git push --force-with-lease=for-car:<远端旧SHA> origin for-car
```

- 只推 `for-car`，不要动 `main` 的远程，也不要 `--force` 推其他分支。
- 用 `--force-with-lease` 带上刚查到的旧 SHA，远端被别人改过时会安全失败。

## 6. 监控 CI 和 Release

```powershell
gh run list -R wedone/myMusic --workflow for-car.yml --limit 5
gh run view <run-id> -R wedone/myMusic --json status,conclusion,jobs
```

- `test` 失败：查看失败日志，修复后重新提交、覆盖推送，再监控。
  ```powershell
  gh run view <run-id> -R wedone/myMusic --log-failed
  ```
- `test` 成功后会进入 `release` 并自动创建 Release。

## 7. 验证发布结果

```powershell
gh release list -R wedone/myMusic --limit 3
gh release view <tag> -R wedone/myMusic --json tagName,name,isDraft,isPrerelease,assets
```

确认：

- 新 Release 是 Latest、非 draft、非 prerelease。
- 资产包含 5 个 APK（all + 4 个 ABI）、`update.json`、`update.apk.sha256`。
- `update.json` 可访问，`versionCode`、`versionName`、`tag` 与本次构建一致，APK URL 与 SHA-256 正确。

## 8. 备注

- 本地 Gradle 环境可能缺依赖，无法本地编译时以 GitHub Actions 的 `test` 和 `release` 结果为准。
- 本流程不处理 TV 模式特殊逻辑，`LayoutMode.Car` 不参与任何 TV 判定。
- `for-car.yml` 使用 `VERSION_CODE: ${{ github.run_number }}1`，沿用既有发布版本号规则。
