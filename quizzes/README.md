# Micronaut Mastery Labs - Quiz System

Interactive quizzes to validate your understanding of each lesson.

## Overview

Each lesson includes a 5-question quiz covering the key concepts. Quizzes use multiple formats:

- **Multiple Choice** - Select the best answer
- **True/False** - Test conceptual understanding
- **Short Answer** - Demonstrate deeper knowledge

## Quiz Structure

All quiz questions are stored in [quiz-items.json](quiz-items.json) with the following structure:

```json
{
  "lessonId": "01",
  "lessonName": "Introduction to Micronaut",
  "questions": [
    {
      "id": "01-q1",
      "type": "multiple-choice",
      "question": "What command starts a Micronaut application?",
      "choices": ["option1", "option2", "option3", "option4"],
      "correctAnswer": 2,
      "explanation": "Detailed explanation here",
      "difficulty": "easy",
      "tags": ["tag1", "tag2"]
    }
  ]
}
```

## Taking a Quiz

### Method 1: Manual (Read from README)

Each lesson's README.md includes a quiz section. Simply read the questions and check your answers against the solutions.

### Method 2: Interactive CLI Tool

```bash
# Install quiz tool (requires Node.js)
npm install -g @micronaut-labs/quiz-cli

# Take a quiz for a specific lesson
quiz-cli --lesson 01

# Take all quizzes
quiz-cli --all

# Review past quiz results
quiz-cli --results
```

### Method 3: Web Interface (Coming Soon)

A web-based quiz interface is planned for future releases.

## Scoring

- **Passing Score**: 80% (4 out of 5 questions)
- **Time Limit**: No time limit (self-paced learning)
- **Attempts**: Unlimited attempts encouraged

### Grading Rubric

| Score | Grade | Recommendation |
|-------|-------|----------------|
| 90-100% | Excellent | Concept mastered, proceed to next lesson |
| 80-89% | Good | Ready to proceed, minor review recommended |
| 70-79% | Fair | Review lesson material before proceeding |
| 0-69% | Needs Improvement | Re-study lesson content |

## Question Types

### Multiple Choice

Select the **best** answer from 4 options.

**Example:**
```
Which annotation marks a controller in Micronaut?

A) @RestController
B) @Controller  ✓
C) @Component
D) @Service

Explanation: @Controller is the Micronaut annotation for REST controllers.
```

### True/False

Determine if the statement is true or false.

**Example:**
```
Micronaut uses reflection-based dependency injection.

False ✓

Explanation: Micronaut uses compile-time DI, avoiding runtime reflection.
```

### Short Answer

Provide a brief answer (2-4 sentences) covering key concepts.

**Example:**
```
Q: What is the main advantage of compile-time dependency injection?

A: Compile-time DI eliminates runtime reflection, resulting in faster
startup times, lower memory usage, and better performance. It also
provides compile-time validation of dependencies.

Keywords: compile-time, reflection, startup, memory, performance
```

For short answers, include the listed keywords for full credit.

## Quiz Statistics

Track your progress across all quizzes:

```bash
# View your quiz statistics
./scripts/quiz-stats.sh

# Example output:
# Total Quizzes Taken: 25/50
# Average Score: 87%
# Lessons Passed: 23/25
# Topics to Review: dependency-injection, reactive-programming
```

## Answer Key

Answer keys are available in two locations:

1. **Each lesson's quiz.md** - Answers at the bottom of the file
2. **quiz-items.json** - Complete database with explanations

## Frequently Asked Questions

### Can I retake quizzes?

Yes! Retake quizzes as many times as needed. Learning is the goal.

### Do I need to pass the quiz to proceed?

While not strictly required, passing the quiz (80%+) ensures you've mastered the concepts before moving forward. Building on shaky foundations leads to confusion later.

### Are quizzes cumulative?

Each quiz focuses on its specific lesson, but later lessons assume knowledge from earlier ones. The capstone project (Lesson 50) tests cumulative knowledge.

### Can I contribute quiz questions?

Yes! See [CONTRIBUTING.md](../CONTRIBUTING.md) for guidelines on submitting quiz questions.

## Tips for Success

1. **Complete the hands-on lab first** - Practical experience aids retention
2. **Review the concept theory** - Understand the "why" behind the answers
3. **Don't guess** - If unsure, review the lesson material
4. **Read explanations** - Even for correct answers, explanations deepen understanding
5. **Track patterns** - If you consistently miss questions on a topic, review that area

## Future Enhancements

Planned improvements to the quiz system:

- [ ] Interactive web interface
- [ ] Spaced repetition system
- [ ] Gamification (badges, streaks)
- [ ] Community leaderboard (opt-in)
- [ ] Video explanations for complex questions
- [ ] AI-powered hints

## Support

Questions about quizzes? Open an issue or discussion:

- [Issues](https://github.com/yourusername/micronaut-mastery-labs/issues)
- [Discussions](https://github.com/yourusername/micronaut-mastery-labs/discussions)

---

**Happy Learning!** 🎓

// Generated by Micronaut Mastery Prompt — verify before production use
