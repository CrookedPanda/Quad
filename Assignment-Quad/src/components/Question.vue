<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { triviaStore } from '../stores/stores/triviaStore'

const store = triviaStore()
const router = useRouter()

const currentIndex = ref(0)
const selectedAnswer = ref(null)
const showResult = ref(false)
const result = ref(null)

const currentQuestion = computed(() => store.questions?.[currentIndex.value] ?? null)
const hasQuestions = computed(() => Array.isArray(store.questions) && store.questions.length > 0)
const isLastQuestion = computed(() => currentIndex.value >= store.questions.length - 1)

function decodeHtml(text) {
  if (!text) return ''
  const parser = new DOMParser()
  const doc = parser.parseFromString(text, 'text/html')
  return doc.documentElement.textContent || ''
}

async function checkSelectedAnswer() {
  if (!currentQuestion.value || !selectedAnswer.value) return

  const payload = {
    questionId: String(currentIndex.value),
    generatedId: currentQuestion.value.generatedId,
    answer: selectedAnswer.value,
  }

  result.value = await store.chkAnswer(payload)
  showResult.value = true
}

function continueQuiz() {
  if (!isLastQuestion.value) {
    currentIndex.value += 1
    selectedAnswer.value = null
    result.value = null
    showResult.value = false
    return
  }

  router.push('/')
}
</script>

<template>
  <div class="page-center">
    <div class="responsive-form">
      <h1 class="mb-6 text-center">Trivia</h1>

      <v-alert v-if="!hasQuestions" type="info" variant="tonal">
        No questions found. Go back and submit the form again.
        <br />
        <v-btn class="mt-4" color="primary" @click="continueQuiz">
          {{ 'Finish' }}
        </v-btn>
      </v-alert>

      <v-card v-else class="pa-5">
        <div class="text-caption mb-2 d-flex justify-space-between w-100">
          <span>
            {{ decodeHtml(currentQuestion.category) }} • {{ currentQuestion.difficulty }}
          </span>
          <span>
            {{ currentIndex + 1 }} / {{ store.questions.length }}
          </span>
        </div>

        <div class="text-h6 mb-4">
          {{ decodeHtml(currentQuestion.question) }}
        </div>

        <div class="d-flex flex-column ga-2">
          <v-btn
            v-for="(answer, index) in currentQuestion.answers"
            :key="index"
            variant="outlined"
            :color="selectedAnswer === answer ? 'primary' : undefined"
            @click="selectedAnswer = answer"
          >
            {{ decodeHtml(answer) }}
          </v-btn>
        </div>

        <div class="mt-5">
          <v-btn
            v-if="!showResult"
            color="primary"
            :disabled="!selectedAnswer"
            @click="checkSelectedAnswer"
          >
            Check answer
          </v-btn>

          <div v-else>
            <v-alert :type="result ? 'success' : 'error'" variant="tonal">
              {{ result ? 'Correct!' : 'Incorrect!' }}
            </v-alert>

            <v-btn class="mt-4" color="primary" @click="continueQuiz">
              {{ isLastQuestion ? 'Finish' : 'Continue' }}
            </v-btn>
          </div>
        </div>
      </v-card>
    </div>
  </div>
</template>

<style scoped>
.page-center {
  min-height: calc(100vh - 64px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.responsive-form {
  width: min(50vw, 700px);
  min-width: 320px;
}
</style>