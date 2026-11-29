package com.example.musicplayer.presentation.auth.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.musicplayer.ui.theme.Black
import com.example.musicplayer.ui.theme.DarkGray
import com.example.musicplayer.ui.theme.Gray

@Composable
fun WelcomePasswordField(
    state: TextFieldState,
    hintText: String?
) {
    Box(
        modifier = Modifier
            .padding(horizontal = 31.dp)
            .height(51.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(5.dp))
            .background(Gray)
    ) {
        BasicSecureTextField(
            state = state,
            textObfuscationMode = TextObfuscationMode.RevealLastTyped,
            textObfuscationCharacter = '*',
            textStyle = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Black,
            ),
            decorator = { innerTextField ->
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp)
                ) {
                    if (state.text.isEmpty() && !hintText.isNullOrEmpty()) {
                        Text(
                            text = hintText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGray
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}