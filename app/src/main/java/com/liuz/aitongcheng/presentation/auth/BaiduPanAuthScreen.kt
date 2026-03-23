package com.liuz.aitongcheng.presentation.auth

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * 百度网盘授权页面
 *
 * 使用说明：
 * 1. 在百度网盘开放平台 (https://pan.baidu.com/union) 注册应用
 * 2. 获取 AppKey 和 AppSecret
 * 3. 配置授权回调地址
 * 4. 将 AppKey 填入下面的 CLIENT_ID
 *
 * OAuth2 授权流程：
 * 1. 用户点击"登录百度网盘"按钮
 * 2. 跳转到百度网盘授权页面
 * 3. 用户授权后，百度网盘会重定向到回调地址
 * 4. 应用需要处理回调，获取 authorization_code
 * 5. 使用 code 换取 access_token
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaiduPanAuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current

    // 百度网盘 OAuth2 配置
    // 请替换为您的实际配置
    val CLIENT_ID = "YOUR_APP_KEY_HERE" // 在百度网盘开放平台获取
    val REDIRECT_URI = "http://localhost/callback" // 授权回调地址
    val SCOPE = "basic,netdisk" // 需要的权限

    // OAuth2 授权 URL
    val authUrl = "https://openapi.baidu.com/oauth/2.0/authorize?" +
            "response_type=code&" +
            "client_id=$CLIENT_ID&" +
            "redirect_uri=$REDIRECT_URI&" +
            "scope=$SCOPE&" +
            "display=mobile"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("百度网盘登录") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "需要登录百度网盘",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "登录后可以访问您在百度网盘中存储的视频文件",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    // 打开浏览器进行授权
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(authUrl))
                    context.startActivity(intent)
                }
            ) {
                Text("登录百度网盘")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "提示：授权后需要在浏览器中完成登录流程",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * 配置说明：
 *
 * 1. 注册百度网盘开放平台账号
 *    访问 https://pan.baidu.com/union 注册开发者账号
 *
 * 2. 创建应用
 *    - 填写应用名称、类型等信息
 *    - 获取 AppKey 和 AppSecret
 *    - 配置授权回调地址
 *
 * 3. 修改配置
 *    将上面的 CLIENT_ID 替换为您的 AppKey
 *    确保 REDIRECT_URI 与百度网盘开放平台配置一致
 *
 * 4. 处理授权回调
 *    需要在 AndroidManifest.xml 中配置 Deep Link 来接收授权回调
 *    示例：
 *    <activity android:name=".AuthCallbackActivity">
 *        <intent-filter>
 *            <action android:name="android.intent.action.VIEW" />
 *            <category android:name="android.intent.category.DEFAULT" />
 *            <category android:name="android.intent.category.BROWSABLE" />
 *            <data android:scheme="http" android:host="localhost" android:path="/callback" />
 *        </intent-filter>
 *    </activity>
 *
 * 5. 获取 Access Token
 *    在回调页面中，从 URL 参数获取 code，然后调用：
 *    POST https://openapi.baidu.com/oauth/2.0/token
 *    参数：
 *    - grant_type=authorization_code
 *    - code=获取到的code
 *    - client_id=您的AppKey
 *    - client_secret=您的AppSecret
 *    - redirect_uri=回调地址
 */
