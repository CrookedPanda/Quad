import { defineStore } from "pinia";
import triviaApi from "../services/triviaApi";

export const triviaStore = defineStore('trivia', {
  state: () => ({
    categories: [],
    difficulties: [],
    types: [],
    encodings: [],
    questions: [],
    correctAnswer: false,
    loading: false,
    error: null,
  }),
  actions: {
    async getTriviaCategory() {
      this.loading = true
      this.error = null

      try {
        const { data } = await triviaApi.get('/trivia/categ')
        this.categories = data
      } catch (err) {
        this.error =
          err.response?.data?.message || err.message || 'Kan trivia categorieën niet laden'
      } finally {
        this.loading = false
      }
    },
    async getTriviaDifficulty() {
      this.loading = true
      this.error = null

      try {
        const { data } = await triviaApi.get('/trivia/diffi')
        this.difficulties = data
      } catch (err) {
        this.error =
          err.response?.data?.message || err.message || 'Kan trivia moeilijkheidsgraden niet laden'
      } finally {
        this.loading = false
      }
    },
    async getTriviaType() {
      this.loading = true
      this.error = null

      try {
        const { data } = await triviaApi.get('/trivia/type')
        this.types = data
      } catch (err) {
        this.error = err.response?.data?.message || err.message || 'Kan trivia types niet laden'
      } finally {
        this.loading = false
      }
    },
    async getTriviaEncoding() {
      this.loading = true
      this.error = null

      try {
        const { data } = await triviaApi.get('/trivia/encod')
        this.encodings = data
      } catch (err) {
        this.error = err.response?.data?.message || err.message || 'Kan trivia encoders niet laden'
      } finally {
        this.loading = false
      }
    },
    async chkAnswer(payload) {
      this.loading = true
      this.error = null

      try {
        const { data } = await triviaApi.post('/trivia/chkAnswer', payload)
        return data
      } catch (err) {
        this.error = err.response?.data?.message || err.message || 'Kan antwoord niet controleren'
        throw err
      } finally {
        this.loading = false
      }
    },
    async postTrivia(payload) {
      this.loading = true
      this.error = null

      try {
        const { data } = await triviaApi.post('/trivia', payload)
        this.questions = data
        return data
      } catch (err) {
        this.error = err.response?.data?.message || err.message || 'Kan vragen niet laden'
        return err
      } finally {
        this.loading = false
      }
    },
  },
})