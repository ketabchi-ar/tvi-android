package ir.tvi.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.tvi.app.ui.TviViewModel
import ir.tvi.app.ui.stringsFor
import ir.tvi.app.ui.theme.TviSurface
import ir.tvi.app.ui.theme.TviTextSecondary
import ir.tvi.app.ui.theme.TviYellow

@Composable
fun ProfileScreen(viewModel: TviViewModel) {
    val session by viewModel.session.collectAsState()
    val strings = stringsFor(session.lang)
    val otpSent by viewModel.otpSent.collectAsState()
    val authMessage by viewModel.authMessage.collectAsState()

    var identifier by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(strings.accountTitle, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val isFa = session.lang == "fa"
            Button(
                onClick = { viewModel.setLanguage("fa") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFa) TviYellow else TviSurface,
                    contentColor = if (isFa) Color.Black else Color.White
                )
            ) {
                Text("فارسی")
            }
            Button(
                onClick = { viewModel.setLanguage("en") },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isFa) TviYellow else TviSurface,
                    contentColor = if (!isFa) Color.Black else Color.White
                )
            ) {
                Text("English")
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (session.isAuthenticated) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TviSurface)
                    .padding(16.dp)
            ) {
                Text(session.username.ifBlank { session.userId }, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("User ID: ${session.userId}", color = TviTextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = viewModel::signOut,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.signOut)
                }
            }
        } else {
            OutlinedTextField(
                value = identifier,
                onValueChange = { identifier = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(strings.identifierLabel) }
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (otpSent) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(strings.otpCodeLabel) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.verifyOtp(identifier, code) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = TviYellow, contentColor = Color.Black)
                ) {
                    Text(strings.verifyOtp, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = { viewModel.requestOtp(identifier) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = TviYellow, contentColor = Color.Black)
                ) {
                    Text(strings.sendOtp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (!authMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(authMessage.orEmpty(), color = TviYellow, fontSize = 13.sp)
        }
    }
}
