package kg.barakat.feature.onboarding.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.auth.rememberGoogleSignIn
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.BarakatTheme
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.designsystem.component.BrandMark
import kg.barakat.core.designsystem.resources.ic_check
import kg.barakat.core.designsystem.resources.ic_google
import kg.barakat.core.designsystem.resources.ic_users
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.login_error_generic
import kg.barakat.feature.onboarding.resources.login_error_network
import kg.barakat.feature.onboarding.resources.login_google
import kg.barakat.feature.onboarding.resources.login_privacy
import kg.barakat.feature.onboarding.resources.login_privacy_link
import kg.barakat.feature.onboarding.resources.login_subtitle
import kg.barakat.feature.onboarding.resources.login_terms
import kg.barakat.feature.onboarding.resources.login_terms_link
import kg.barakat.feature.onboarding.resources.login_title
import kg.barakat.feature.onboarding.resources.login_worker
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import kg.barakat.core.designsystem.resources.Res as DesignRes

private val TitleStyle = TextStyle(fontSize = 30.sp, lineHeight = 36.sp)
private val LinkStyle = SpanStyle(
    color = BarakatColors.Emerald500,
    textDecoration = TextDecoration.Underline,
)

@Composable
internal fun LoginRoute(viewModel: LoginViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val googleSignIn = rememberGoogleSignIn(
        onResult = { viewModel.onAction(LoginAction.GoogleFinished(it)) },
    )
    LoginScreen(
        state = state,
        onAction = { action ->
            if (action == LoginAction.GoogleStarted) googleSignIn.start()
            viewModel.onAction(action)
        },
    )
}

@Composable
internal fun LoginScreen(state: LoginUiState, onAction: (LoginAction) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(BarakatColors.Surface)
            .systemBarsPadding()
            .padding(horizontal = Barakat.spacing.s5),
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            BrandMark(size = 72.dp)
            Spacer(Modifier.height(Barakat.spacing.s5))
            Text(
                text = stringResource(Res.string.login_title),
                style = Barakat.type.title.merge(TitleStyle),
                color = BarakatColors.Ink,
            )
            Text(
                text = stringResource(Res.string.login_subtitle),
                style = Barakat.type.body,
                color = BarakatColors.InkMuted,
                modifier = Modifier.padding(top = Barakat.spacing.s2),
            )
            Spacer(Modifier.height(Barakat.spacing.s5))
            LoginButtons(isSigningIn = state.isSigningIn, onAction = onAction)
            state.error?.let { LoginErrorText(it) }
            Spacer(Modifier.height(Barakat.spacing.s5))
            PrivacyNote()
        }
        TermsText(Modifier.padding(vertical = Barakat.spacing.s4))
    }
}

@Composable
private fun LoginButtons(isSigningIn: Boolean, onAction: (LoginAction) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3)) {
        BarakatButton(
            text = stringResource(Res.string.login_google),
            icon = vectorResource(DesignRes.drawable.ic_google),
            iconTint = Color.Unspecified,
            style = BarakatButtonStyle.Surface,
            enabled = !isSigningIn,
            onClick = { onAction(LoginAction.GoogleStarted) },
            modifier = Modifier.fillMaxWidth(),
        )
        BarakatButton(
            text = stringResource(Res.string.login_worker),
            icon = vectorResource(DesignRes.drawable.ic_users),
            style = BarakatButtonStyle.Secondary,
            onClick = { onAction(LoginAction.WorkerCode) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun LoginErrorText(error: LoginError) {
    val message = when (error) {
        LoginError.Network -> Res.string.login_error_network
        LoginError.Generic -> Res.string.login_error_generic
    }
    Text(
        text = stringResource(message),
        style = Barakat.type.label,
        color = BarakatColors.Danger500,
        modifier = Modifier.padding(top = Barakat.spacing.s3),
    )
}

@Composable
private fun PrivacyNote() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = Modifier
            .fillMaxWidth()
            .background(BarakatColors.Emerald100, RoundedCornerShape(BarakatRadius.md))
            .padding(Barakat.spacing.s4),
    ) {
        Icon(
            imageVector = vectorResource(DesignRes.drawable.ic_check),
            contentDescription = null,
            tint = BarakatColors.Emerald700,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = stringResource(Res.string.login_privacy),
            style = Barakat.type.body,
            color = BarakatColors.Emerald900,
        )
    }
}

@Composable
private fun TermsText(modifier: Modifier = Modifier) {
    val terms = stringResource(Res.string.login_terms_link)
    val privacy = stringResource(Res.string.login_privacy_link)
    val template = stringResource(Res.string.login_terms, terms, privacy)
    val text = buildAnnotatedString {
        append(template)
        listOf(terms, privacy).forEach { link ->
            val start = template.indexOf(link)
            if (start >= 0) addStyle(LinkStyle, start, start + link.length)
        }
    }
    Text(
        text = text,
        style = Barakat.type.caption,
        color = BarakatColors.InkMuted,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth(),
    )
}

@Preview
@Composable
private fun LoginScreenPreview() = BarakatTheme {
    LoginScreen(state = LoginUiState(), onAction = {})
}
