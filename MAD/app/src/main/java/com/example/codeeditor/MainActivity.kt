package com.example.codeeditor

import android.content.Context
import android.os.Bundle
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codeeditor.ui.theme.CodeEditorTheme
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    private lateinit var fileManager: FileManager
    private var currentFileName by mutableStateOf("Untitled")
    private val editorState = TextEditorState()

    override fun onPause() {
        super.onPause()
        saveFile(currentFileName)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val clipboardManager = LocalClipboardManager.current
            val syntaxRules = loadSyntaxRules(this, "python.json")
            var showMiniToolbar by remember { mutableStateOf(false) }
            var showFindReplace by remember { mutableStateOf(false) }
            var showCompilerInterface by remember { mutableStateOf(false) }
            val drawerState = rememberDrawerState(DrawerValue.Closed)
            var compileOutput by remember { mutableStateOf("") }
            val scope = rememberCoroutineScope()
            val context = LocalContext.current

            var resultContent by remember { mutableStateOf("") }
            var showResult by remember { mutableStateOf(false) }

            // Auto-save changes
            LaunchedEffect(editorState.textField.value) {
                snapshotFlow { editorState.textField.value }
                    .debounce(500)
                    .collect {
                        editorState.commitChange()
                        saveFile(currentFileName)
                    }
            }

            //Navigation Drawer

            fileManager = FileManager(context)

            CodeEditorTheme {
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        DrawerContent(
                            initialFileName = currentFileName,
                            context = this,
                            onNewFile = { createNewFile(it) },
                            onOpenFile = { openFile(it) },
                            onSaveFile = { saveFile(it) }
                        )
                    }
                )


                //Topbar

                {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        topBar = {
                            TopAppBar(
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = Color(0xFF2F3B69)
                                ),
                                title = {
                                    Text(
                                        buildAnnotatedString {
                                            withStyle(
                                                style = SpanStyle(
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            ) {
                                                append("\uD83D\uDCDDCode+           ")
                                            }
                                            withStyle(
                                                style = SpanStyle(
                                                    fontSize = 12.sp,
                                                    color = Color.White
                                                )
                                            ) {
                                                append(currentFileName)
                                            }
                                        }
                                    )
                                },
                                navigationIcon = {
                                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                        Icon(
                                            imageVector = Icons.Default.Menu,
                                            contentDescription = "Menu Bar",
                                            tint = Color.White
                                        )
                                    }
                                },
                                actions = {
                                    IconButton(onClick = { showFindReplace = !showFindReplace }) {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = "Find",
                                            tint = Color.White
                                        )
                                    }
                                    IconButton(onClick = { showMiniToolbar = !showMiniToolbar }) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Editing Option",
                                            tint = Color.White
                                        )
                                    }
                                }
                            )
                        },
                        bottomBar = {
                            BottomAppBar(
                                containerColor = Color(0xFF2F3B69),
                                actions = {
                                    // Undo button
                                    IconButton(onClick = { editorState.undo() }) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.undo),
                                            contentDescription = "Undo",
                                            tint = Color.White
                                        )
                                    }

                                    // Redo button
                                    IconButton(onClick = { editorState.redo() }) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.redo),
                                            contentDescription = "Redo",
                                            tint = Color.White
                                        )
                                    }

                                    // Spacer to push Output button to center
                                     Spacer(modifier = Modifier.weight(0.71f))

                                    // Output button centered
                                    Button(
                                        onClick = {
                                            resultContent = loadResultFile(currentFileName, context)
                                            showResult = true
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                                    ) {
                                        Text(
                                            text = "Output",
                                            color = Color(0xFF2F3B69),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )
                                    }

                                    // Spacer to balance layout
                                    Spacer(modifier = Modifier.weight(1f))
                                },



                                //Delete function

                                floatingActionButton = {
                                    IconButton(
                                        onClick = {
                                            editorState.textField.value = editorState.textField.value.copy(text = "")
                                            compileOutput = ""
                                            showCompilerInterface = false
                                        }
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.delete),
                                            contentDescription = "Delete",
                                            tint = Color.White
                                        )
                                    }
                                }
                            )
                        }

                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .padding(innerPadding)
                                .fillMaxSize()
                                .background(Color.White)

                        ) {

                            if (showCompilerInterface) {
                                CompilerInterface(
                                    clipboardManager,
                                    compileOutput,
                                    onClose = { showCompilerInterface = false }
                                )
                            }

                            if (showFindReplace) {
                                FindReplaceBar(
                                    editorState = editorState,
                                    onClose = { showFindReplace = false }
                                )
                            }

                            if (showMiniToolbar) {
                                MiniToolbar(
                                    onCut = { cutText(editorState.textField.value, { editorState.onTextChange(it) }, clipboardManager) },
                                    onCopy = { copyText(editorState.textField.value, clipboardManager) },
                                    onPaste = { pasteText(editorState.textField.value, { editorState.onTextChange(it) }, clipboardManager) },
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .background(Color.White)
                                )
                            }

                            // Editor + Compile button at bottom
                            Column(
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            ) {
                                CodeEditor(
                                    modifier = Modifier.weight(1f),
                                    editorState = editorState,
                                    syntaxRules = syntaxRules,
                                    showResult = showResult,
                                    resultContent = resultContent
                                )

                                // Compile button centered at bottom
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Button(
                                        onClick = {
                                            compileCode(
                                                context,
                                                editorState.textField.value.text,
                                                fileManager,
                                                currentFileName
                                            ) { output ->
                                                compileOutput = output
                                                showCompilerInterface = true
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2F3B69))
                                    ) {
                                        Text(
                                            text = "Compile",
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Load result file
    private fun loadResultFile(currentFileName: String, context: Context): String {
        val resultFileName = currentFileName.substringBeforeLast(".") + "_result.txt"
        val file = File(context.filesDir, resultFileName)
        val fileToRead = if (file.exists()) file
        else File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), resultFileName)
        return if (fileToRead.exists()) fileToRead.readText()
        else "Result file not found!"
    }

    private fun createNewFile(filename: String) {
        val file = fileManager.createNewFile(filename)
        currentFileName = file
        editorState.textField.value = TextFieldValue("")
    }

    private fun saveFile(filename: String) {
        fileManager.saveFile(filename, editorState.textField.value.text)
    }

    private fun openFile(filename: String) {
        val content = fileManager.openFile(filename)
        editorState.textField.value = TextFieldValue(content)
        currentFileName = filename
    }
}

@Composable
fun CodeEditor(
    modifier: Modifier,
    editorState: TextEditorState,
    syntaxRules: SyntaxRules,
    showResult: Boolean,
    resultContent: String
) {
    val editorText = editorState.textField.value
    val scrollState = rememberScrollState()
    val lines = editorText.text.split("\n").ifEmpty { listOf("") }

    Column(modifier = modifier.verticalScroll(scrollState)) {
        if (showResult) {
            Text(
                text = resultContent,
                fontSize = 14.sp,
                color = Color.Black,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEFEFEF))
                    .padding(8.dp)
            )
        }

        Row {
            Column(
                modifier = Modifier
                    .width(50.dp)
                    .padding(end = 4.dp)
            ) {
                lines.forEachIndexed { i, _ ->
                    Text(
                        text = "${i + 1} |",
                        style = TextStyle(fontSize = 16.sp, color = Color.DarkGray),
                        modifier = Modifier
                            .height(24.dp)
                            .padding(vertical = 2.dp)
                    )
                }
            }
            BasicTextField(
                value = editorText,
                onValueChange = { editorState.onTextChange(it) },
                textStyle = TextStyle(fontSize = 16.sp,color=Color.Transparent, lineHeight = 24.sp),
                modifier = Modifier.weight(1f).fillMaxHeight(),
                decorationBox = { innerTextField ->
                    Box {
                        Text(
                            text = highlightSyntax(editorText.text, syntaxRules),
                            style = TextStyle(fontSize = 16.sp, lineHeight = 24.sp)
                        )
                        if (editorText.text.isEmpty()) {
                            Text("Type here...", color = Color.Gray, lineHeight = 24.sp)
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}


fun highlightSyntax(text: String, rules: SyntaxRules): AnnotatedString {
    return buildAnnotatedString {
        // Apply default black color to entire text
        addStyle(SpanStyle(color = Color.DarkGray), 0, text.length)
        append(text)

        // Highlight keywords
        rules.keywords.forEach { keyword ->
            "\\b$keyword\\b".toRegex().findAll(text).forEach { match ->
                addStyle(SpanStyle(color = Color(0xFF569CD6)), match.range.first, match.range.last + 1)
            }
        }

        // Highlight comments
        rules.comments.forEach { comment ->
            Regex("${Regex.escape(comment)}.*").findAll(text).forEach { match ->
                addStyle(SpanStyle(color = Color(0xFF6A9955)), match.range.first, match.range.last + 1)
            }
        }

        // Highlight strings
        val stringRegex = Regex("\".*?\"|'.*?'")
        stringRegex.findAll(text).forEach { match ->
            addStyle(SpanStyle(color = Color(0xFFD69D85)), match.range.first, match.range.last + 1)
        }
        // Highlight data types
        rules.dataTypes.forEach { dataType ->
            "\\b${Regex.escape(dataType)}\\b".toRegex().findAll(text).forEach { match ->
                addStyle(
                    SpanStyle(color = Color(0xFF2E8B57)), // 💡 Optional: use a distinct color for data types
                    match.range.first,
                    match.range.last + 1
                )
            }
        }

    }
}


