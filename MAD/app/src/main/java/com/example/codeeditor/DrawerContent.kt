package com.example.codeeditor

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp




// Composable drawer UI with options to create, open, and save files
@Composable
fun DrawerContent(
    initialFileName: String,
    context: Context,
    onNewFile: (String) -> Unit,
    onOpenFile: (String) -> Unit,
    onSaveFile: (String) -> Unit
) {
    var fileName = remember { mutableStateOf(initialFileName) }
    var showDialog = remember { mutableStateOf(false) }
    var showSaveDialog = remember { mutableStateOf(false) }
    var showOpenDialog = remember { mutableStateOf(false) }
    val extensions = listOf(".kt", ".txt", ".java")
    var selectedExtension = remember { mutableStateOf(extensions.first()) }



    Column(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(0.7f)
            .background(Color(0xFFFFFFFF))
            .padding(vertical = 32.dp, horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // Header
        Text(
            "\uD83D\uDCDDCode+",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2F3B69),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Divider(
            color = Color(0xFF2F3B69),
            thickness=1.dp
        )

        // Drawer items with icons
        NavigationDrawerItem(
            label = { Text("New File", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2F3B69) ,
            ) },
            selected = false,
            onClick = { showDialog.value = true },
            icon = { Icon(Icons.Default.Edit, contentDescription = "New File", tint = Color(0xFF2F3B69)) },
            modifier = Modifier.fillMaxWidth(),

            )

        NavigationDrawerItem(
            label = { Text("Open", fontSize = 18.sp, fontWeight = FontWeight.Bold ,color = Color(0xFF2F3B69) ,
            ) },
            selected = false,
            onClick = { showOpenDialog.value = true },
            icon = { Icon(Icons.Default.Search, contentDescription = "Open File", tint = Color(0xFF2F3B69)) },
            modifier = Modifier.fillMaxWidth()
        )

        NavigationDrawerItem(
            label = { Text("Save", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2F3B69),)
            },
            selected = false,
            onClick = { showSaveDialog.value = true },
            icon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Save File", tint = Color(0xFF2F3B69,)) },
            modifier = Modifier.fillMaxWidth(),
        )


// Show "New File" dialog
        if (showDialog.value) {
            var expanded = remember { mutableStateOf(false) }

            AlertDialog(
                onDismissRequest = { showDialog.value = false },
                containerColor = Color(0xFF2F3B69),
                confirmButton = {
                    TextButton(onClick = {
                        val finalName = if (fileName.value.endsWith(selectedExtension.value)) {
                            fileName.value
                        } else {
                            fileName.value + selectedExtension.value
                        }
                        onNewFile(finalName)
                        showDialog.value = false
                    }) { Text("OK", color = Color.White) } // text white for contrast
                },
                dismissButton = {
                    TextButton(onClick = { showDialog.value = false }) { Text("Cancel", color = Color.White) }
                },
                title = { Text("Create New File", color = Color.White) },
                text = {
                    Column {
                        OutlinedTextField(
                            value = fileName.value,
                            onValueChange = { fileName.value = it },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            trailingIcon = { Text(selectedExtension.value) }
                        )
                        Button(onClick = { expanded.value = !expanded.value }) {
                            Text("Select extension")
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Arrow Down")
                        }
                        DropdownMenu(
                            expanded = expanded.value,
                            onDismissRequest = { expanded.value = false }
                        ) {
                            extensions.forEach { ext ->
                                DropdownMenuItem(
                                    text = { Text(ext) },
                                    onClick = {
                                        selectedExtension.value = ext
                                        expanded.value = false
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }


// Show "Save File" dialog
        if (showSaveDialog.value) {
            AlertDialog(
                onDismissRequest = { showSaveDialog.value = false },
                containerColor = Color(0xFF2F3B69),
                confirmButton = {
                    TextButton(onClick = {
                        val finalName = if (fileName.value.endsWith(selectedExtension.value)) {
                            fileName.value
                        } else {
                            fileName.value + selectedExtension.value
                        }
                        onSaveFile(finalName)
                        fileName.value = ""
                        showSaveDialog.value = false
                    }) { Text("OK", color = Color.White) }
                },
                dismissButton = {
                    TextButton(onClick = { showSaveDialog.value = false }) { Text("Cancel", color = Color.White) }
                },
                title = { Text("Save the file", color = Color.White) }
            )
        }

// Show "Open File" dialog
        if (showOpenDialog.value) {
            val files = context.filesDir.listFiles()?.toList() ?: emptyList()
            AlertDialog(
                onDismissRequest = { showOpenDialog.value = false },
                containerColor = Color(0xFF2F3B69),
                title = { Text("Select a file", color = Color.White) },
                text = {
                    LazyColumn(modifier = Modifier.height(200.dp)) {
                        items(files.size) { index ->
                            val file = files[index]
                            Text(
                                text = file.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp)
                                    .clickable {
                                        onOpenFile(file.name)
                                        showOpenDialog.value = false
                                    },
                                color = Color.White
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showOpenDialog.value = false }) { Text("Cancel", color = Color.White) }
                }
            )
        }

    }}