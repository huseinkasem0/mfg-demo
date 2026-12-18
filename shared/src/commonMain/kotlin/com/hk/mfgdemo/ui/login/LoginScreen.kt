package com.hk.mfgdemo.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.hk.mfgdemo.ui.format.label
import com.hk.mfgdemo.ui.theme.MfgColors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun LoginScreen(onSignIn: () -> Unit) {
    var user by remember { mutableStateOf("") }
    // Not saved across restarts on purpose.
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MfgColors.Yellow, RoundedCornerShape(30.dp))
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Image(
                painter = painterResource(Res.drawable.logo_dark),
                contentDescription = "MFG Invest",
                modifier = Modifier.size(width = 120.dp, height = 104.dp),
            )
            Text(
                text = stringResource(Res.string.login_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MfgColors.OnYellow,
                modifier = Modifier.semantics { heading() },
            )
        }
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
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
