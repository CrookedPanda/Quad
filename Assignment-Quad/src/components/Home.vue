<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { triviaStore } from '../stores/stores/triviaStore'
import router from '@/router/index.js'

const store = triviaStore()
const formRef = ref(null)

const form = reactive({
  amount: 10,
  category: null,
  type: null,
  encoding: null,
  difficulty: null,
})

const minQuestionAmount = 1
const maxQuestionAmount = 50
const showError = ref(0)

const requiredRule = (value) => !!value || 'This field is required.'
const amountRule = (value) =>
  Number(value) >= minQuestionAmount && Number(value) <= maxQuestionAmount
    ? true
    : 'Number has to be between ' + minQuestionAmount + ' and ' + maxQuestionAmount + '.'

const categoryOptions = computed(() =>
  Array.isArray(store.categories)
    ? store.categories.map((category) => ({
        title: category.name ?? category.category ?? category.title ?? 'Unknown',
        value: category.id ?? category.name ?? category.category ?? category.title,
      }))
    : [],
)

const difficultyOptions = computed(() =>
  Array.isArray(store.difficulties)
    ? store.difficulties.map((difficulty) => ({
        title: difficulty,
        value: difficulty,
      }))
    : [],
)

const typeOptions = computed(() =>
  Array.isArray(store.types)
    ? store.types.map((type) => ({
        title: type,
        value: type,
      }))
    : [],
)

const encodingOptions = computed(() =>
  Array.isArray(store.encodings)
    ? store.encodings.map((encoding) => ({
        title: encoding,
        value: encoding,
      }))
    : [],
)

onMounted(async () => {
  await Promise.all([
    store.getTriviaCategory(),
    store.getTriviaDifficulty(),
    store.getTriviaType(),
    store.getTriviaEncoding(),
  ])
})

async function submitForm() {
  const result = await formRef.value?.validate()

  if (!result?.valid) return

  const payload = {
    amount: form.amount,
    ...(form.category ? { category: form.category } : {}),
    ...(form.type ? { type: form.type } : {}),
    ...(form.encoding ? { encoding: form.encoding } : {}),
    ...(form.difficulty ? { difficulty: form.difficulty } : {}),
  }

  const message = await store.postTrivia(payload)
  console.log(message.response)
  if (message?.response?.status === 500) {
    showError.value = 500
  }
  else if (message?.response?.status === 429) {
    showError.value = 429
  }
  else {
    await router.push('/question')
  }
}
</script>

<template>
  <div class="page-center">
    <div class="responsive-form">
      <h1 class="mb-6 text-center">Welcome to Trivia</h1>

      <v-form ref="formRef" class="w-100" @submit.prevent="submitForm">
        <v-text-field
          v-model.number="form.amount"
          type="number"
          min="1"
          max="100"
          label="Amount of questions"
          :rules="[requiredRule, amountRule]"
          required
        />

        <v-select
          v-model="form.category"
          :items="categoryOptions"
          item-title="title"
          item-value="value"
          label="Category"
        />

        <v-select
          v-model="form.difficulty"
          :items="difficultyOptions"
          item-title="title"
          item-value="value"
          label="Difficulty"
        />

        <v-select
          v-model="form.type"
          :items="typeOptions"
          item-title="title"
          item-value="value"
          label="Type"
        />

        <v-select
          v-model="form.encoding"
          :items="encodingOptions"
          item-title="title"
          item-value="value"
          label="Encoding"
        />

        <div class="d-flex ga-2 mt-4 justify-center">
          <v-btn type="submit">Get questions</v-btn>
          <v-btn
            type="button"
            @click="
              Object.assign(form, {
                amount: 10,
                category: null,
                type: null,
                encoding: null,
                difficulty: null,
              })
            "
          >
            Clear fields
          </v-btn>
        </div>
        <v-alert v-if="showError === 500" :type="'error'" variant="tonal">
          {{ 'Something went wrong, please try again later.' }}
        </v-alert>
        <v-alert v-else-if="showError === 429" :type="'error'" variant="tonal">
          {{ 'The API is rate limited, please try again later.' }}
        </v-alert>
      </v-form>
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