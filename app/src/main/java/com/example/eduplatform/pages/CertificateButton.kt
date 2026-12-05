package com.example.eduplatform.pages

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eduplatform.data.Certificate

@Composable
fun CertificateButton(userName: String, courseTitle: String, score: Int, total: Int) {
    val context = LocalContext.current
    Button(
        onClick = {
            val uri = Certificate.create(context, userName, courseTitle, score, total)
            if (uri == null) {
                Toast.makeText(context, "Sertifikatni saqlab bo'lmadi", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(context, "Sertifikat galereyaga saqlandi", Toast.LENGTH_SHORT).show()
                try {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "image/jpeg"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(send, "Sertifikatni ulashish"))
                } catch (e: Exception) {
                }
            }
        },
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFFACC15),
            contentColor = Color(0xFF0F172A)
        )
    ) {
        Icon(Icons.Default.EmojiEvents, null)
        Spacer(Modifier.width(8.dp))
        Text("Sertifikatni olish", fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}