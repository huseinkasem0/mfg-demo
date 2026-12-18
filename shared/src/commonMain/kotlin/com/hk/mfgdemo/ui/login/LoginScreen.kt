package com.hk.mfgdemo.ui.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.login_button
import com.hk.mfgdemo.resources.login_hint
import com.hk.mfgdemo.resources.login_password
import com.hk.mfgdemo.resources.login_title
import com.hk.mfgdemo.resources.login_user
import com.hk.mfgdemo.resources.logo_dark
import com.hk.mfgdemo.ui.components.AppButton
import com.hk.mfgdemo.ui.components.LabelledField
import com.hk.mfgdemo.ui.components.Skyline
import com.hk.mfgdemo.ui.format.label
import com.hk.mfgdemo.ui.motion.StatusBarIcons
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val LoginBars = listOf<Long>(22, 34, 28, 46, 38, 57, 49, 66, 58, 74, 69, 88, 100)

@Composable
fun LoginScreen(onSignIn: () -> Unit) {
    var user by remember { mutableStateOf("") }
    // Not saved across restarts on purpose.
    var password by remember { mutableStateOf("") }

    val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    StatusBarIcons(dark = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MfgColors.Yellow)
            .imePadding()
            .fillMaxHeight(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Image(
                painter = painterResource(Res.drawable.logo_dark),
                contentDescription = "MFG Invest",
                modifier = if (keyboardOpen) Modifier.size(width = 64.dp, height = 56.dp) else Modifier.size(width = 120.dp, height = 104.dp),
            )
            Text(
                text = stringResource(Res.string.login_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MfgColors.OnYellow,
                modifier = Modifier.semantics { heading() },
            )
            // Decoration only: the shape of the logo, growing.
            // It makes room when the keyboard is open, so the sign-in button stays in view.
            AnimatedVisibility(visible = !keyboardOpen) {
                Skyline(
                    values = LoginBars,
                    modifier = Modifier.fillMaxWidth().height(170.dp),
                )
            }
            if (keyboardOpen) Spacer(Modifier.height(16.dp))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(MfgColors.Background, RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            LabelledField(
                label = stringResource(Res.string.login_user),
                value = user,
                onValueChange = { user = it },
                keyboardType = KeyboardType.Email,
            )
            LabelledField(
                label = stringResource(Res.string.login_password),
                value = password,
                onValueChange = { password = it },
                keyboardType = KeyboardType.Password,
                visualTransformation = PasswordVisualTransformation(),
            )
            AppButton(
                text = stringResource(Res.string.login_button),
                onClick = onSignIn,
                enabled = user.isNotBlank() && password.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(Res.string.login_hint),
                style = MaterialTheme.typography.bodyLarge,
                color = MfgColors.Pending,
            )
        }
    }
}
