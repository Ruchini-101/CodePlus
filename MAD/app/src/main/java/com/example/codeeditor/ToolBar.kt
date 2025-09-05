package com.example.codeeditor


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

@Composable
fun MiniToolbar(
    onCut: () -> Unit,
    onCopy: () -> Unit,
    onPaste: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(Color(0x992f3b69)) // #2f3b69 with 60% opacity
            .fillMaxWidth()
            .padding(4.dp)
    ) {
        IconButton(
            onClick = onCut,
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_cut), // replace with your cut icon
                contentDescription = "Cut"
            )
        }

        IconButton(
            onClick = onCopy,
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_copy), // replace with your copy icon
                contentDescription = "Copy"
            )
        }

        IconButton(
            onClick = onPaste,
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_paste), // replace with your paste icon
                contentDescription = "Paste"
            )
        }
    }
}


