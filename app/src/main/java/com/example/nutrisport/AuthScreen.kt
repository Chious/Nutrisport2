package com.example.nutrisport

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.nutrisport.ui.theme.Black
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.nutrisport.ui.theme.FontSize
import com.example.nutrisport.ui.theme.Gray
import com.example.nutrisport.ui.theme.Orange
import com.example.nutrisport.ui.theme.Resources
import com.example.nutrisport.ui.theme.RobotoCondensedFont
import com.example.nutrisport.ui.theme.White
import com.mmk.kmpauth.firebase.google.GoogleButtonUiContainerFirebase
import com.mmk.kmpauth.uihelper.google.GoogleSignInButton
import com.mmk.kmpauth.google.GoogleButtonUiContainer
import com.mmk.kmpauth.uihelper.google.GoogleSignInButton

enum class AuthStatus {
   None,
   Loading,
   Success,
   NetworkError
}

@Preview()
@Composable
fun AuthScreen(){
   val authStatus = remember { mutableStateOf(AuthStatus.None) }
   val coroutineScope = rememberCoroutineScope()
   var loadingState by remember { mutableStateOf(false) }

   // 自動清除訊息
   LaunchedEffect(authStatus.value) {
      if (authStatus.value == AuthStatus.Success || authStatus.value == AuthStatus.NetworkError) {
         delay(3000) // 3秒後清除訊息
         authStatus.value = AuthStatus.None
      }
   }

   Box(modifier = Modifier.fillMaxSize()) {
      Surface(
         modifier = Modifier.fillMaxSize(),
         color = White
      ) {
         Column(
            modifier = Modifier
               .fillMaxSize()
               .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
         ) {
            // 上方空白區域
            Spacer(modifier = Modifier.weight(1f))

            // 中央內容
            Column(
               horizontalAlignment = Alignment.CenterHorizontally,
               verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
               Text(
                  text = "NUTRISPORT",
                  color = Orange,
                  fontSize = FontSize.EXTRA_LARGE,
                  fontWeight = FontWeight.ExtraBold,
                  fontFamily = RobotoCondensedFont()
               )

               Text(text = "Sign in to continue")
            }

            // 下方空白區域
            Spacer(modifier = Modifier.weight(1f))

            // 底部按鈕
            GoogleButtonUiContainerFirebase(
               linkAccount = false,
               onResult = {
                  result ->
                     result.onSuccess {
                        user ->
                     }.onFailure {
                        error ->
                     }
               }
            ) {
               GoogleLoginButton(
                  isLoading = authStatus.value == AuthStatus.Loading,
                  onStatusChange = { status ->
                     coroutineScope.launch {
                        authStatus.value = AuthStatus.Loading
                        delay(1000) // 模擬網路延遲
                        authStatus.value = status
                     }
                  },
                  onClick = {
                     this@GoogleButtonUiContainerFirebase.onClick()
                  }
               )
            }
         }
      }

      StatusMessage(authStatus.value)
   }
}

@Composable
fun StatusMessage(status: AuthStatus) {
   AnimatedVisibility(
      visible = status == AuthStatus.Success || status == AuthStatus.NetworkError,
      enter = slideInVertically(
         initialOffsetY = { -it },
         animationSpec = tween(durationMillis = 300)
      ),
      exit = slideOutVertically(
         targetOffsetY = { -it },
         animationSpec = tween(durationMillis = 300)
      ),
      modifier = Modifier
         .fillMaxWidth()
         .padding(horizontal = 16.dp, vertical = 8.dp)
   ) {
      when (status) {
         AuthStatus.Success -> {
            Box(
               modifier = Modifier
                  .fillMaxWidth()
                  .background(
                     Color.Green.copy(alpha = 0.1f),
                     RoundedCornerShape(8.dp)
                  )
                  .border(
                     1.dp,
                     Color.Green,
                     RoundedCornerShape(8.dp)
                  )
                  .padding(12.dp)
            ) {
               Text(
                  text = "✓ Authenticated successfully!",
                  color = Color.Green.copy(alpha = 0.8f),
                  fontSize = FontSize.REGULAR,
                  fontWeight = FontWeight.Medium,
                  modifier = Modifier.fillMaxWidth()
               )
            }
         }
         AuthStatus.NetworkError -> {
            Box(
               modifier = Modifier
                  .fillMaxWidth()
                  .background(
                     Color.Red.copy(alpha = 0.1f),
                     RoundedCornerShape(8.dp)
                  )
                  .border(
                     1.dp,
                     Color.Red,
                     RoundedCornerShape(8.dp)
                  )
                  .padding(12.dp)
            ) {
               Text(
                  text = "✗ Internet connection is unavailable.",
                  color = Color.Red.copy(alpha = 0.8f),
                  fontSize = FontSize.REGULAR,
                  fontWeight = FontWeight.Medium,
                  modifier = Modifier.fillMaxWidth()
               )
            }
         }
         else -> {
            // 其他狀態不顯示任何內容
         }
      }
   }
}

@Composable
fun GoogleLoginButton(
   primaryText: String = "Sign in with Google",
   secondaryText: String = "Please wait ...",
   isLoading: Boolean = false,
   onStatusChange: (AuthStatus) -> Unit = {},
   onClick: () -> Unit = {}
){
   Button(
      modifier = Modifier
         .fillMaxWidth()
         .border(1.dp, Gray.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
      colors = ButtonDefaults.buttonColors(
         containerColor = Gray.copy(alpha = 0.8f),
         contentColor = Black
      ),
      shape = RoundedCornerShape(8.dp),
      enabled = !isLoading, // 載入時禁用按鈕
      onClick = {
        onClick()
      }
   ) {
      Row(
         horizontalArrangement = Arrangement.spacedBy(8.dp),
         verticalAlignment = Alignment.CenterVertically
      ) {
         if (isLoading) {
            CircularProgressIndicator(
               modifier = Modifier.size(16.dp),
               strokeWidth = 2.dp,
               color = Black
            )
         } else {
            Image(
               painter = painterResource(id = Resources.Image.GoogleLogo),
               contentDescription = "Google Logo",
               modifier = Modifier.size(20.dp)
            )
         }

         Text(
            text = if (isLoading) secondaryText else primaryText
         )
      }
   }
}