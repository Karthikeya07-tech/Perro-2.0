package com.example.perro20.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.perro20.data.RobotAction
import com.example.perro20.ui.theme.Perro20Theme
import com.example.perro20.ui.theme.SirenaBlack
import com.example.perro20.ui.theme.SirenaInk
import com.example.perro20.ui.theme.SirenaMaroon
import com.example.perro20.ui.theme.SirenaMuted
import com.example.perro20.ui.theme.SirenaRed
import com.example.perro20.ui.theme.SirenaWhite

private val poseActions = listOf(
    RobotAction.NEUTRAL,
    RobotAction.SIT,
    RobotAction.STAND,
    RobotAction.BOW,
    RobotAction.SHAKE,
    RobotAction.SHAKE_OFF,
    RobotAction.TILT_LEFT,
    RobotAction.TILT_RIGHT,
    RobotAction.DIG,
    RobotAction.PEE,
)

@Composable
fun ControlsScreen(
    state: ControlsUiState,
    onBack: () -> Unit,
    onAction: (RobotAction) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ready = state.link == ControlsLink.Ready && !state.busy
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SirenaBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 22.dp)
        ) {
            Text(
                text = "Back",
                color = SirenaWhite.copy(alpha = 0.78f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clickable(onClick = onBack)
                    .padding(vertical = 8.dp)
            )
            Text(
                text = "Controls",
                color = SirenaWhite,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = state.robotName,
                color = SirenaRed,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(SirenaWhite)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                StatusLine(state)
                if (state.link == ControlsLink.Closed) {
                    Spacer(modifier = Modifier.height(16.dp))
                    MaroonButton(text = "Try again", onClick = onRetry)
                }
                Spacer(modifier = Modifier.height(22.dp))
                SectionLabel("Drive", "Keeps moving until stop")
                Spacer(modifier = Modifier.height(12.dp))
                ActionButton(
                    action = RobotAction.FRONT,
                    selected = state.active == RobotAction.FRONT,
                    enabled = ready,
                    onClick = { onAction(RobotAction.FRONT) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionButton(
                        action = RobotAction.MOVE_LEFT,
                        selected = state.active == RobotAction.MOVE_LEFT,
                        enabled = ready,
                        onClick = { onAction(RobotAction.MOVE_LEFT) },
                        modifier = Modifier.weight(1f),
                    )
                    ActionButton(
                        action = RobotAction.MOVE_RIGHT,
                        selected = state.active == RobotAction.MOVE_RIGHT,
                        enabled = ready,
                        onClick = { onAction(RobotAction.MOVE_RIGHT) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionButton(
                        action = RobotAction.TURN_LEFT,
                        selected = state.active == RobotAction.TURN_LEFT,
                        enabled = ready,
                        onClick = { onAction(RobotAction.TURN_LEFT) },
                        modifier = Modifier.weight(1f),
                    )
                    ActionButton(
                        action = RobotAction.TURN_RIGHT,
                        selected = state.active == RobotAction.TURN_RIGHT,
                        enabled = ready,
                        onClick = { onAction(RobotAction.TURN_RIGHT) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ActionButton(
                    action = RobotAction.BACK,
                    selected = state.active == RobotAction.BACK,
                    enabled = ready,
                    onClick = { onAction(RobotAction.BACK) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(26.dp))
                SectionLabel("Poses", "Plays once, then holds")
                Spacer(modifier = Modifier.height(12.dp))
                poseActions.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { action ->
                            ActionButton(
                                action = action,
                                selected = state.active == action,
                                enabled = ready,
                                onClick = { onAction(action) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, bottom = 16.dp)
            ) {
                Button(
                    onClick = { onAction(RobotAction.STOP) },
                    enabled = state.link == ControlsLink.Ready && !state.busy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.active?.holds == true) SirenaRed else SirenaMaroon,
                        contentColor = SirenaWhite,
                        disabledContainerColor = SirenaMaroon.copy(alpha = 0.35f),
                        disabledContentColor = SirenaWhite.copy(alpha = 0.7f),
                    )
                ) {
                    Text(
                        text = "Stop",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusLine(state: ControlsUiState) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (state.link == ControlsLink.Connecting || state.busy) {
            CircularProgressIndicator(
                color = SirenaMaroon,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
        }
        Text(
            text = state.error ?: state.status,
            color = if (state.error != null) SirenaRed else SirenaMuted,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun SectionLabel(title: String, caption: String) {
    Text(
        text = title.uppercase(),
        color = SirenaMaroon,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = caption,
        color = SirenaMuted,
        fontSize = 13.sp,
    )
}

@Composable
private fun ActionButton(
    action: RobotAction,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) SirenaMaroon else Color(0xFFF2F2F2),
            contentColor = if (selected) SirenaWhite else SirenaInk,
            disabledContainerColor = if (selected) SirenaMaroon.copy(alpha = 0.55f) else Color(0xFFF2F2F2),
            disabledContentColor = if (selected) SirenaWhite else SirenaMuted,
        )
    ) {
        Text(
            text = action.label,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun MaroonButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SirenaMaroon,
            contentColor = SirenaWhite,
        )
    ) {
        Text(text = text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ControlsPreview() {
    Perro20Theme {
        ControlsScreen(
            state = ControlsUiState(
                link = ControlsLink.Ready,
                robotName = "PERRO R&D",
                active = RobotAction.FRONT,
                status = "Forward until stop",
            ),
            onBack = {},
            onAction = {},
            onRetry = {},
        )
    }
}
