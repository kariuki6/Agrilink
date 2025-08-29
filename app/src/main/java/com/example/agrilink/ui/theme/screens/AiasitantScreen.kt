package com.example.agrilink.ui.theme.screens.ai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
fun AIAssistantScreen(navController: NavHostController) {
    var userMessage by remember { mutableStateOf(TextFieldValue("")) }
    var messages by remember { mutableStateOf(listOf("Welcome! Ask me any farming question.")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "AI Farming Assistant",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(messages) { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }

        OutlinedTextField(
            value = userMessage,
            onValueChange = { userMessage = it },
            label = { Text("Ask a question...") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                val question = userMessage.text.trim()
                if (question.isNotEmpty()) {
                    val answer = getFarmingAdvice(question)
                    messages = messages + "You: $question" + "AI: $answer"
                    userMessage = TextFieldValue("")
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Send")
        }
    }
}

fun getFarmingAdvice(question: String): String {
    return when {

        question.contains("maize", true) -> """
            Maize Tips:
            - Plant at the start of the rainy season.
            - Use NPK fertilizer (23:23:0) during planting and top dress with UREA.
            - Weed twice within the first 6 weeks.
            - Common pests: Fall armyworm – control with early scouting and recommended pesticides.
            - Harvest when cobs are dry and kernels hard.
        """.trimIndent()


        question.contains("tomato", true) -> """
            Tomato Tips:
            - Use well-drained soil with pH 6.0–7.0.
            - Water regularly, avoid waterlogging.
            - Apply mulch to retain moisture.
            - Common diseases: Early blight & late blight – use fungicides and crop rotation.
            - Support plants with stakes to prevent fruit rot.
        """.trimIndent()

        question.contains("beans", true) -> """
            Beans Tips:
            - Plant in well-drained loamy soil.
            - Avoid excessive nitrogen fertilizer; use DAP for planting.
            - Pest: Bean fly – apply seed dressing and monitor early.
            - Harvest when pods turn yellow and dry.
        """.trimIndent()

        question.contains("pest", true) || question.contains("insect", true) -> """
            Pest Management:
            - Practice crop rotation to break pest cycles.
            - Use organic pesticides like neem oil or garlic spray.
            - Keep fields weed-free to reduce pest hiding spots.
            - Encourage beneficial insects (ladybugs, spiders).
        """.trimIndent()

        question.contains("climate", true) || question.contains("weather", true) -> """
            Climate Tips:
            - For dry regions: Choose drought-tolerant crops like sorghum, millet, cowpeas.
            - For rainy seasons: Improve drainage to avoid waterlogging.
            - Always check local rainfall forecast before planting.
            - Practice water harvesting techniques.
        """.trimIndent()


        question.contains("disease", true) || question.contains("fungus", true) -> """
            Disease Management:
            - Rotate crops to avoid soil-borne diseases.
            - Remove and burn infected plant materials.
            - Use certified disease-free seeds.
            - Apply appropriate fungicides if symptoms appear.
        """.trimIndent()


        else -> "I'm still learning! Try asking about maize, tomatoes, beans, pests, climate, or diseases."
    }
}
