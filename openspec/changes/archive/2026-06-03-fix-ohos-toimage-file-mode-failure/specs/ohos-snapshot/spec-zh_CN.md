## 新增需求

### 需求：OHOS toImage 的 FILE 模式在成功时返回正确状态码

HarmonyOS 上 `toImage(ImageType.FILE)` 成功时，系统 SHALL 返回 `code=0`，并在 `data` 中返回文件路径。

#### 场景：FILE 模式截图成功

- **WHEN** 用户在 HarmonyOS 上调用 `view.toImage(ImageType.FILE)`
- **AND** ArkTS 的 `componentSnapshot.get` 成功，且 `KRPixelMapUtil.toFile` 保存了图片
- **THEN** C++ 层 SHALL 返回 `code=0`，并在 `data` 中返回文件 URI
- **AND** 业务回调 SHALL 收到非空文件路径

### 需求：OHOS toImage 的 FILE 模式在失败时返回有意义的错误

HarmonyOS 上 `toImage(ImageType.FILE)` 失败时，系统 SHALL 返回可读的 `message`。

#### 场景：FILE 模式在 ArkTS 层截图失败

- **WHEN** 用户在 HarmonyOS 上调用 `view.toImage(ImageType.FILE)`
- **AND** ArkTS 的 `componentSnapshot.get` 失败
- **THEN** C++ 层 SHALL 通过回调收到错误
- **AND** 业务回调 SHALL 收到 `code=-1` 和非空 `message`

#### 场景：FILE 模式截图返回空路径

- **WHEN** 用户在 HarmonyOS 上调用 `view.toImage(ImageType.FILE)`
- **AND** ArkTS 回调返回空 `path`
- **THEN** C++ 层 SHALL 返回 `code=-1` 和 `message="snapshot path is empty"`
