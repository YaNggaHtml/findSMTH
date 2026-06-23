package com.findsmth.ui.settings

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.findsmth.R
import com.findsmth.ui.theme.CosmicColors
import kotlinx.coroutines.delay

private const val AI_STUDIO_URL = "https://aistudio.google.com/apikey"

private fun normalizeApiKey(raw: String): String =
    raw.replace(Regex("\\s+"), "").trim()

@Composable
fun ApiKeySetupPanel(
    apiKeyInput: String,
    onApiKeyChange: (String) -> Unit,
    hasSavedKey: Boolean,
    isTesting: Boolean,
    showSuccess: Boolean,
    onTest: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var visibleSteps by remember { mutableIntStateOf(0) }
    var keyVisible by remember { mutableStateOf(false) }

    val successScale by animateFloatAsState(
        targetValue = if (showSuccess) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "successScale"
    )

    LaunchedEffect(Unit) {
        for (step in 1..4) {
            delay(120L * step)
            visibleSteps = step
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Key,
                contentDescription = null,
                tint = CosmicColors.MoonSilver,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = stringResource(R.string.api_key_guide_title),
                color = CosmicColors.StarWhite,
                style = MaterialTheme.typography.titleSmall
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        GuideStep(
            number = 1,
            text = stringResource(R.string.api_key_guide_step1),
            visible = visibleSteps >= 1
        )
        GuideStep(
            number = 2,
            text = stringResource(R.string.api_key_guide_step2),
            visible = visibleSteps >= 2
        )
        GuideStep(
            number = 3,
            text = stringResource(R.string.api_key_guide_step3),
            visible = visibleSteps >= 3
        )
        GuideStep(
            number = 4,
            text = stringResource(R.string.api_key_guide_step4),
            visible = visibleSteps >= 4
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(AI_STUDIO_URL))
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, CosmicColors.MoonSilver)
        ) {
            Icon(
                Icons.Outlined.OpenInNew,
                contentDescription = null,
                tint = CosmicColors.MoonSilver,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                stringResource(R.string.api_key_open_studio),
                color = CosmicColors.MoonSilver
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = apiKeyInput,
            onValueChange = { onApiKeyChange(normalizeApiKey(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.settings_api_key_label)) },
            placeholder = { Text(stringResource(R.string.settings_api_key_hint)) },
            singleLine = true,
            visualTransformation = if (keyVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onSave() }),
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val clip = context.getSystemService(Context.CLIPBOARD_SERVICE)
                                as? ClipboardManager
                            val pasted = clip?.primaryClip?.getItemAt(0)?.coerceToText(context)
                                ?.toString()
                                .orEmpty()
                            if (pasted.isNotBlank()) {
                                onApiKeyChange(normalizeApiKey(pasted))
                            }
                        }
                    ) {
                        Icon(
                            Icons.Outlined.ContentPaste,
                            contentDescription = stringResource(R.string.api_key_paste),
                            tint = CosmicColors.MoonSilver
                        )
                    }
                    IconButton(onClick = { keyVisible = !keyVisible }) {
                        Icon(
                            imageVector = if (keyVisible) {
                                Icons.Outlined.VisibilityOff
                            } else {
                                Icons.Outlined.Visibility
                            },
                            contentDescription = stringResource(
                                if (keyVisible) R.string.api_key_hide else R.string.api_key_show
                            ),
                            tint = CosmicColors.MoonSilver
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = CosmicColors.StarWhite,
                unfocusedTextColor = CosmicColors.StarWhite,
                focusedBorderColor = CosmicColors.MoonSilver,
                unfocusedBorderColor = CosmicColors.Border,
                focusedLabelColor = CosmicColors.MoonSilver,
                unfocusedLabelColor = CosmicColors.StarDim,
                cursorColor = CosmicColors.StarWhite
            )
        )

        if (hasSavedKey && !showSuccess) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.api_key_already_saved),
                color = CosmicColors.MoonSilver,
                style = MaterialTheme.typography.bodySmall
            )
        }

        AnimatedVisibility(
            visible = showSuccess,
            enter = fadeIn(tween(300)) + expandVertically(),
            exit = fadeOut(tween(200)) + shrinkVertically()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CosmicColors.MoonSilver.copy(alpha = 0.12f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .scale(successScale.coerceIn(0f, 1f))
                        .clip(CircleShape)
                        .background(CosmicColors.StarWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = CosmicColors.SpaceBlack,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.api_key_saved_success),
                    color = CosmicColors.StarWhite,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onTest,
                enabled = apiKeyInput.length >= 20 && !isTesting,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CosmicColors.MoonSilver)
            ) {
                if (isTesting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = CosmicColors.MoonSilver,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        stringResource(R.string.test_ai),
                        color = CosmicColors.MoonSilver,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            Button(
                onClick = onSave,
                enabled = apiKeyInput.length >= 20,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CosmicColors.StarWhite,
                    contentColor = CosmicColors.SpaceBlack
                )
            ) {
                Text(
                    stringResource(R.string.save),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun GuideStep(
    number: Int,
    text: String,
    visible: Boolean
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(350, easing = FastOutSlowInEasing)) +
            slideInVertically(
                initialOffsetY = { it / 3 },
                animationSpec = tween(350, easing = FastOutSlowInEasing)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .border(1.dp, CosmicColors.MoonSilver.copy(alpha = 0.6f), CircleShape)
                    .background(CosmicColors.Surface),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    color = CosmicColors.StarWhite,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            Text(
                text = text,
                color = CosmicColors.StarDim,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
