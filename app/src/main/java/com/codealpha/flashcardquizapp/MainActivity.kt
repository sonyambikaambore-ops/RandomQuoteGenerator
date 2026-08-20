package com.codealpha.flashcardquizapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

data class Flashcard(
    val question: String,
    val answer: String
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                FlashcardApp(this)
            }
        }
    }
}

fun loadFlashcards(context: Context): SnapshotStateList<Flashcard> {

    val list = mutableStateListOf<Flashcard>()

    val preferences = context.getSharedPreferences(
        "flashcards",
        Context.MODE_PRIVATE
    )

    val savedData = preferences.getString("cards", null)

    if (savedData != null) {

        try {
            val jsonArray = JSONArray(savedData)

            for (i in 0 until jsonArray.length()) {

                val obj = jsonArray.getJSONObject(i)

                list.add(
                    Flashcard(
                        obj.getString("question"),
                        obj.getString("answer")
                    )
                )
            }

        } catch (e: Exception) {
            // If saved data is damaged, use default cards
        }
    }

    if (list.isEmpty()) {

        list.add(
            Flashcard(
                "What is Android?",
                "Android is a mobile operating system developed by Google."
            )
        )

        list.add(
            Flashcard(
                "What is IoT?",
                "IoT stands for Internet of Things."
            )
        )

        list.add(
            Flashcard(
                "What is AI?",
                "AI stands for Artificial Intelligence."
            )
        )

        list.add(
            Flashcard(
                "What is a smartphone?",
                "A smartphone is a mobile device with advanced computing features."
            )
        )
    }

    return list
}

fun saveFlashcards(
    context: Context,
    flashcards: List<Flashcard>
) {

    val jsonArray = JSONArray()

    flashcards.forEach { card ->

        val jsonObject = JSONObject()

        jsonObject.put("question", card.question)
        jsonObject.put("answer", card.answer)

        jsonArray.put(jsonObject)
    }

    val preferences = context.getSharedPreferences(
        "flashcards",
        Context.MODE_PRIVATE
    )

    preferences.edit()
        .putString("cards", jsonArray.toString())
        .apply()
}

@androidx.compose.runtime.Composable
fun FlashcardApp(context: Context) {

    val flashcards = remember {
        loadFlashcards(context)
    }

    var currentIndex by remember {
        mutableStateOf(0)
    }

    var showAnswer by remember {
        mutableStateOf(false)
    }

    var showAddScreen by remember {
        mutableStateOf(false)
    }

    var showEditScreen by remember {
        mutableStateOf(false)
    }

    if (showAddScreen) {

        AddFlashcardScreen(
            onSave = { question, answer ->

                flashcards.add(
                    Flashcard(question, answer)
                )

                saveFlashcards(context, flashcards)

                currentIndex = flashcards.lastIndex
                showAnswer = false
                showAddScreen = false
            },
            onCancel = {
                showAddScreen = false
            }
        )

        return
    }

    if (showEditScreen) {

        val card = flashcards[currentIndex]

        EditFlashcardScreen(
            oldQuestion = card.question,
            oldAnswer = card.answer,

            onSave = { question, answer ->

                flashcards[currentIndex] =
                    Flashcard(question, answer)

                saveFlashcards(context, flashcards)

                showAnswer = false
                showEditScreen = false
            },

            onCancel = {
                showEditScreen = false
            }
        )

        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Flashcard Quiz",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(50.dp))

        val card = flashcards[currentIndex]

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp),
            shape = RoundedCornerShape(20.dp)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = if (showAnswer) "Answer" else "Question",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(25.dp))

                Text(
                    text = if (showAnswer)
                        card.answer
                    else
                        card.question,

                    fontSize = 25.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(35.dp))

        Button(
            onClick = {
                showAnswer = !showAnswer
            }
        ) {

            Text(
                text = if (showAnswer)
                    "Show Question"
                else
                    "Show Answer"
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.Center
        ) {

            Button(
                onClick = {

                    if (currentIndex > 0) {
                        currentIndex--
                        showAnswer = false
                    }
                }
            ) {
                Text("Previous")
            }

            Spacer(modifier = Modifier.width(25.dp))

            Button(
                onClick = {

                    if (currentIndex < flashcards.lastIndex) {
                        currentIndex++
                        showAnswer = false
                    }
                }
            ) {
                Text("Next")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.Center
        ) {

            Button(
                onClick = {
                    showEditScreen = true
                }
            ) {
                Text("Edit")
            }

            Spacer(modifier = Modifier.width(25.dp))

            Button(
                onClick = {

                    if (flashcards.size > 1) {

                        flashcards.removeAt(currentIndex)

                        if (currentIndex > flashcards.lastIndex) {
                            currentIndex = flashcards.lastIndex
                        }

                        showAnswer = false

                        saveFlashcards(context, flashcards)
                    }
                }
            ) {
                Text("Delete")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                showAddScreen = true
            }
        ) {
            Text("Add Flashcard")
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Card ${currentIndex + 1} of ${flashcards.size}",
            fontSize = 20.sp
        )
    }
}

@androidx.compose.runtime.Composable
fun AddFlashcardScreen(
    onSave: (String, String) -> Unit,
    onCancel: () -> Unit
) {

    var question by remember {
        mutableStateOf("")
    }

    var answer by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(50.dp))

        Text(
            text = "Add Flashcard",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(50.dp))

        OutlinedTextField(
            value = question,
            onValueChange = {
                question = it
            },
            label = {
                Text("Enter Question")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(25.dp))

        OutlinedTextField(
            value = answer,
            onValueChange = {
                answer = it
            },
            label = {
                Text("Enter Answer")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(35.dp))

        Button(
            onClick = {

                if (
                    question.trim().isNotEmpty() &&
                    answer.trim().isNotEmpty()
                ) {
                    onSave(
                        question.trim(),
                        answer.trim()
                    )
                }
            }
        ) {
            Text("Save Flashcard")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onCancel
        ) {
            Text("Cancel")
        }
    }
}

@androidx.compose.runtime.Composable
fun EditFlashcardScreen(
    oldQuestion: String,
    oldAnswer: String,
    onSave: (String, String) -> Unit,
    onCancel: () -> Unit
) {

    var question by remember {
        mutableStateOf(oldQuestion)
    }

    var answer by remember {
        mutableStateOf(oldAnswer)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(50.dp))

        Text(
            text = "Edit Flashcard",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(50.dp))

        OutlinedTextField(
            value = question,
            onValueChange = {
                question = it
            },
            label = {
                Text("Edit Question")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(25.dp))

        OutlinedTextField(
            value = answer,
            onValueChange = {
                answer = it
            },
            label = {
                Text("Edit Answer")
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(35.dp))

        Button(
            onClick = {

                if (
                    question.trim().isNotEmpty() &&
                    answer.trim().isNotEmpty()
                ) {
                    onSave(
                        question.trim(),
                        answer.trim()
                    )
                }
            }
        ) {
            Text("Save Changes")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onCancel
        ) {
            Text("Cancel")
        }
    }
}