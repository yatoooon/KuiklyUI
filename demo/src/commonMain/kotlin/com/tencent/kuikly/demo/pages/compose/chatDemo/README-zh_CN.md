<div align = center>

# AI 聊天示例

</div>

## 示例效果

<div style="display: flex; flex-wrap: wrap; justify-content: center; gap: 20px;">
    <img src="/img/chatdemo_android.png" width=150 />
    <img src="/img/chatdemo_ios.png" width=150 />
    <img src="/img/chatdemo_ohos.jpg" width=150 />
</div>

## 申请 API Key

本示例使用腾讯混元大模型进行对话，并通过兼容 OpenAI 的接口发送请求。API Key 的详细申请方式请参阅[腾讯云文档](https://cloud.tencent.com/document/product/1729/111008)，主要步骤如下：

- 注册并完成个人或企业实名认证后，登录[腾讯云](https://cloud.tencent.com/)。
- 腾讯混元大模型 API 已开放使用，请前往[控制台](https://console.cloud.tencent.com/hunyuan/settings)开通服务。
- 打开[控制台 > 开始接入](https://console.cloud.tencent.com/hunyuan/start)，选择 OpenAI SDK 接入方式并创建 API Key。

获得 API Key 后，将其填写到 `ChatDemo.kt` 文件的 `companion object` 中：

```Kotlin
companion object {
    ...
    private const val CHAT_API_KEY = "<YUANBAO-API-KEY>"
    ...
}
```

也可以接入其他兼容 OpenAI API 的模型。除 `CHAT_API_KEY` 外，还需要修改 `CHAT_URL` 和 `CHAT_MODEL`。

```Kotlin
companion object {
    ...
    private const val CHAT_URL = "https://URL/v1/chat/completions"
    private const val CHAT_MODEL = "model"
    private const val CHAT_API_KEY = "<YUANBAO-API-KEY>"
    ...
}
```

## 各平台编译说明

本示例在不同平台采用不同的 AI 请求实现：Android 和 iOS 使用 ktor 发起 SSE 网络请求，HarmonyOS 使用原生方法发起 SSE 网络请求。因此，运行示例前需要修改部分代码；如不修改，只会返回默认的 Markdown 文本。

### Android 和 iOS

- 在 `ChatDemo.kt` 中取消以下函数的注释，并导入对应的 ktor 包：

```Kotlin
/* Android 和 iOS 使用 ktor 发起请求 */
private suspend fun sendStreamMessage(
    client: HttpClient,
    url: String,
    model: String,
    apiKey: String,
    prompt: String,
    chatList: MutableList<String>,
) {
    try {
        withContext(Dispatchers.Main) {
            chatList.add("")
        }
        val msgIndex = chatList.lastIndex
        var streamingMsg = ""

        withContext(Dispatchers.IO) {
            val response: HttpResponse = client.post(url) {
                headers {
                    append("Authorization", "Bearer $apiKey")
                    append("Content-Type", "application/json")
                    append("Accept", "text/event-stream")
                }
                setBody(
                    """
                    {
                        "model": "$model",
                        "messages": [{"role": "user", "content": "$prompt"}],
                        "stream": true
                    }
                    """.trimIndent()
                )
            }

            val channel: ByteReadChannel = response.bodyAsChannel()

            while (!channel.isClosedForRead) {
                val line = channel.readUTF8Line() ?: break
                if (line.startsWith("data:")) {
                    val data = line.removePrefix("data: ").trim()
                    if (data == "[DONE]") break
                    val delta = extractContentFromDelta(data)
                    if (delta.isNotEmpty()) {
                        streamingMsg += delta
                        withContext(Dispatchers.Main) {
                            chatList[msgIndex] = streamingMsg
                        }
                    }
                }
            }
        }
    } catch (e: Exception) {
        withContext(Dispatchers.Main) {
            chatList.add("[错误：${e.message}]")
        }
    }
}
```

- 在 `ChatDemo.kt` 第 220 行附近，取消 Android 和 iOS 请求逻辑的注释：

```Kotlin
GlobalScope.launch {
    // Android 和 iOS 通过 ktor 接口发送并处理消息
    sendStreamMessage(
        client = NetworkClient.client as HttpClient,
        url = CHAT_URL,
        model = CHAT_MODEL,
        apiKey = CHAT_API_KEY,
        prompt = messageToSend,
        chatList = chatList
    )

    /* OHOS 通过原生桥接模块发送并处理消息
    sendOhosMessage(
        url = CHAT_URL,
        model = CHAT_MODEL,
        apiKey = CHAT_API_KEY,
        prompt = messageToSend,
        chatList = chatList
    ) */
}

/* 注释掉默认的模拟回复文本
GlobalScope.launch {
    chatList.add("")
    markdown.forEachIndexed { index, _ ->
        delay(16)
        chatList[chatList.lastIndex] =
            markdown.substring(0, index + 1)
    }
} */
```

- 重新同步项目，然后构建并运行。

### HarmonyOS

- 注释掉 Android 和 iOS 使用的 `sendStreamMessage` 函数及 ktor 相关导入。
- 在 `ChatDemo.kt` 第 220 行附近，取消 HarmonyOS 请求逻辑的注释：

```Kotlin
GlobalScope.launch {
    /* Android 和 iOS 通过 ktor 接口发送并处理消息
    sendStreamMessage(
        client = NetworkClient.client as HttpClient,
        url = CHAT_URL,
        model = CHAT_MODEL,
        apiKey = CHAT_API_KEY,
        prompt = messageToSend,
        chatList = chatList
    ) */

    // OHOS 通过原生桥接模块发送并处理消息
    sendOhosMessage(
        url = CHAT_URL,
        model = CHAT_MODEL,
        apiKey = CHAT_API_KEY,
        prompt = messageToSend,
        chatList = chatList
    )
}

/* 注释掉默认的模拟回复文本
GlobalScope.launch {
    chatList.add("")
    markdown.forEachIndexed { index, _ ->
        delay(16)
        chatList[chatList.lastIndex] =
            markdown.substring(0, index + 1)
    }
} */
```

- 重新构建并运行。

## 单独接入 Markdown 渲染组件

配置 Maven 仓库并添加依赖：

```gradle
maven("https://mirrors.tencent.com/nexus/repository/maven-public/")
```

```gradle
dependencies {
    implementation("com.tencent.kuiklybase:markdown:${version}")
}
```

> Android 和 iOS 的最新版本为 0.1.0，HarmonyOS 的最新版本为 0.1.0-ohos。
