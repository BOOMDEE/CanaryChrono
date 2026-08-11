package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.util.AppLanguage
import com.example.util.LocalizedStrings

@Composable
fun CustomListDialog(
    appLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var listName by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(LocalizedStrings.newListTitle(appLanguage)) },
        text = {
            Column {
                OutlinedTextField(
                    value = listName,
                    onValueChange = {
                        listName = it
                        if (it.isNotBlank()) isError = false
                    },
                    label = { Text(LocalizedStrings.listNameLabel(appLanguage)) },
                    placeholder = { Text("例: 学习, 编程, 学校, 个人") },
                    isError = isError,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_list_name_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (listName.isBlank()) {
                        isError = true
                    } else {
                        onConfirm(listName.trim())
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("save_list_button")
            ) {
                Text(LocalizedStrings.save(appLanguage))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(LocalizedStrings.cancel(appLanguage))
            }
        }
    )
}
