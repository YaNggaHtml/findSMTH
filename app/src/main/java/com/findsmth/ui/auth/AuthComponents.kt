package com.findsmth.ui.auth

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.findsmth.R
import com.findsmth.ui.theme.CosmicColors
import com.findsmth.ui.theme.CosmicScaffold

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = CosmicColors.StarWhite,
        unfocusedTextColor = CosmicColors.MoonSilver,
        focusedBorderColor = CosmicColors.StarWhite,
        unfocusedBorderColor = CosmicColors.Border,
        cursorColor = CosmicColors.StarWhite,
        focusedLabelColor = CosmicColors.MoonSilver,
        unfocusedLabelColor = CosmicColors.StarDim
    )

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CosmicColors.Border.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        colors = fieldColors,
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun AuthPrimaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CosmicColors.StarWhite,
            contentColor = CosmicColors.SpaceBlack,
            disabledContainerColor = CosmicColors.Border,
            disabledContentColor = CosmicColors.StarDim
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.height(20.dp),
                color = CosmicColors.SpaceBlack,
                strokeWidth = 2.dp
            )
        } else {
            Text(text.uppercase())
        }
    }
}

@Composable
fun AuthFormScaffold(
    title: String,
    subtitle: String,
    errorMessage: String?,
    content: @Composable () -> Unit,
    primaryAction: @Composable () -> Unit,
    secondaryAction: @Composable () -> Unit
) {
    CosmicScaffold(title = title) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = CosmicColors.StarDim
            )

            Spacer(modifier = Modifier.height(24.dp))

            content()

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage,
                    color = CosmicColors.MoonSilver,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            primaryAction()
            Spacer(modifier = Modifier.height(8.dp))
            secondaryAction()
        }
    }
}

@Composable
fun AuthLinkButton(text: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(text, color = CosmicColors.MoonSilver)
    }
}
