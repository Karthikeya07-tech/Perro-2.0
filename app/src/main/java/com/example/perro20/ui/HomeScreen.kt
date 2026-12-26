package com.example.perro20.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.perro20.data.RobotInfo
import com.example.perro20.ui.theme.Perro20Theme
import com.example.perro20.ui.theme.SirenaBlack
import com.example.perro20.ui.theme.SirenaInk
import com.example.perro20.ui.theme.SirenaLine
import com.example.perro20.ui.theme.SirenaMaroon
import com.example.perro20.ui.theme.SirenaMuted
import com.example.perro20.ui.theme.SirenaRed
import com.example.perro20.ui.theme.SirenaWhite

@Composable
fun HomeScreen(
    state: HomeUiState,
    onRetry: () -> Unit,
    onControls: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val info = (state as? HomeUiState.Ready)?.info
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SirenaBlack)
    ) {
        BrandHeader(
            headline = info?.name ?: "One app for\nevery Sirena robot.",
            stage = info?.stage,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(SirenaWhite)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            when (state) {
                HomeUiState.Loading -> LoadingBody()
                is HomeUiState.Error -> ErrorBody(message = state.message, onRetry = onRetry)
                is HomeUiState.Ready -> InfoBody(info = state.info, onControls = onControls)
            }
        }
    }
}

@Composable
private fun BrandHeader(headline: String, stage: String?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 32.dp)
    ) {
        SirenaMark()
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "NINO  ·  TWIST  ·  PERRO  ·  ROBOTIC ARMS",
            color = SirenaWhite.copy(alpha = 0.72f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.1.sp,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = headline,
            color = SirenaWhite,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 40.sp,
        )
        if (stage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stage,
                color = SirenaWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.6.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(SirenaWhite.copy(alpha = 0.12f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun SirenaMark() {
    Column {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(start = 8.dp)
        ) {
            Eye()
            Eye()
        }
        Text(
            text = "Sirena",
            color = SirenaRed,
            fontSize = 46.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.8).sp,
            modifier = Modifier.offset(y = (-4).dp)
        )
    }
}

@Composable
private fun Eye() {
    Box(
        modifier = Modifier
            .size(width = 18.dp, height = 22.dp)
            .clip(RoundedCornerShape(50))
            .background(SirenaWhite),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .offset(y = 1.dp)
                .clip(CircleShape)
                .background(SirenaBlack)
        )
    }
}

@Composable
private fun LoadingBody() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        CircularProgressIndicator(color = SirenaMaroon, strokeWidth = 3.dp)
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Joining the robot network",
            color = SirenaInk,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Reading the robot at 192.168.4.1",
            color = SirenaMuted,
            fontSize = 15.sp,
        )
    }
}

@Composable
private fun ErrorBody(message: String, onRetry: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Robot unavailable",
            color = SirenaInk,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            color = SirenaMuted,
            fontSize = 15.sp,
            lineHeight = 22.sp,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SirenaMaroon,
                contentColor = SirenaWhite,
            )
        ) {
            Text(
                text = "Try again",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun InfoBody(info: RobotInfo, onControls: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "CONNECTED",
            color = SirenaMaroon,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Local Wi-Fi only",
            color = SirenaMuted,
            fontSize = 14.sp,
        )
        Spacer(modifier = Modifier.height(22.dp))
        Button(
            onClick = onControls,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SirenaMaroon,
                contentColor = SirenaWhite,
            )
        ) {
            Text(
                text = "Controls",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(modifier = Modifier.height(22.dp))
        DetailRow(label = "Firmware", value = info.firmware)
        DetailRow(label = "Access-point MAC", value = info.mac)
        DetailRow(label = "Address", value = info.ip)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = SirenaMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.1.sp,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            color = SirenaInk,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(SirenaLine)
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeReadyPreview() {
    Perro20Theme {
        HomeScreen(
            state = HomeUiState.Ready(
                RobotInfo(
                    name = "PERRO R&D",
                    mac = "AA:BB:CC:DD:EE:FF",
                    firmware = "6d0a227-dirty",
                    stage = "R & D",
                    ip = "192.168.4.1",
                )
            ),
            onRetry = {},
            onControls = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomeLoadingPreview() {
    Perro20Theme {
        HomeScreen(state = HomeUiState.Loading, onRetry = {}, onControls = {})
    }
}
