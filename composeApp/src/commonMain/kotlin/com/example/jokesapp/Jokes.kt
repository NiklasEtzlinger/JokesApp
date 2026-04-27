package com.example.jokesapp

enum class JokeCategory(val label: String) {
    DadJoke("Dad Joke"),
    Pun("Pun"),
    Riddle("Riddle"),
    OneLiner("One-liner"),
    Tech("Tech"),
}

data class Joke(
    val id: Int,
    val category: JokeCategory,
    val setup: String,
    val punchline: String,
    val likes: Int,
)

val Jokes: List<Joke> = listOf(
    Joke(1, JokeCategory.DadJoke, "Why don't scientists trust atoms?", "Because they make up everything.", 12453),
    Joke(2, JokeCategory.Pun, "I told my wife she was drawing her eyebrows too high.", "She looked surprised.", 8921),
    Joke(3, JokeCategory.Riddle, "What has keys but can't open a single lock?", "A piano.", 5612),
    Joke(4, JokeCategory.OneLiner, "I'm reading a book about anti-gravity.", "It's impossible to put down.", 14207),
    Joke(5, JokeCategory.DadJoke, "Why did the scarecrow win an award?", "Because he was outstanding in his field.", 9876),
    Joke(6, JokeCategory.Pun, "I used to be a banker, but I lost interest.", "Then I became a baker — needed the dough.", 4231),
    Joke(7, JokeCategory.Riddle, "The more you take, the more you leave behind. What am I?", "Footsteps.", 7104),
    Joke(8, JokeCategory.Tech, "Why do programmers prefer dark mode?", "Because light attracts bugs.", 22318),
    Joke(9, JokeCategory.OneLiner, "Parallel lines have so much in common.", "It's a shame they'll never meet.", 6543),
    Joke(10, JokeCategory.DadJoke, "What do you call a fake noodle?", "An impasta.", 11290),
    Joke(11, JokeCategory.Tech, "How many software engineers does it take to change a lightbulb?", "None — that's a hardware problem.", 3019),
    Joke(12, JokeCategory.Pun, "I'm friends with 25 letters of the alphabet.", "I don't know Y.", 5840),
)

sealed class CategoryFilter {
    data object All : CategoryFilter()
    data class One(val category: JokeCategory) : CategoryFilter()
}

fun List<Joke>.filteredBy(filter: CategoryFilter): List<Joke> = when (filter) {
    CategoryFilter.All -> this
    is CategoryFilter.One -> this.filter { it.category == filter.category }
}

fun formatLikes(count: Int): String = if (count >= 1000) {
    val k = count / 1000.0
    val rounded = (k * 10).toInt() / 10.0
    if (rounded % 1.0 == 0.0) "${rounded.toInt()}k" else "${rounded}k"
} else count.toString()
