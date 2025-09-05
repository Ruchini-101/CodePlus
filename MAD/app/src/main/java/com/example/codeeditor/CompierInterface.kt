package com.example.codeeditor

import androidx.compose.ui.platform.ClipboardManager

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString

@Composable
fun CompilerInterface(
    clipboardManager: ClipboardManager,
    compileOutput: String,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { onClose() },
        title = { Text("Compiler Result") },
        text = { Text(compileOutput) },
        confirmButton = {
            Row {
                Button(onClick = {
//                    val pathOnly = compileOutput.substringAfter("Kotlin file saved at ").trim()
                    var pathOnly = compileOutput.substringAfter("Kotlin file saved at ")
                    // remove only new line / carriage return if present
                    pathOnly = pathOnly.removeSuffix("\n").removeSuffix("\r")
                    if (pathOnly.isNotEmpty()) {
                        clipboardManager.setText(AnnotatedString(pathOnly))
                    }
                }) {
                    Text("Copy")
                }

                Button(onClick = { onClose() }) {
                    Text("OK")
                }
            }
        },
                containerColor = Color(0xFF2F3B69),
    )
}