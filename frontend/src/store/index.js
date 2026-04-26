import { createStore } from 'vuex'

export default createStore({
  state() {
    return {
      isLoggedIn: localStorage.getItem('isLoggedIn') === 'true',
      userNickname: localStorage.getItem('userNickname') || '',
      pendingComments: 0
    }
  },
  mutations: {
    SET_LOGGED_IN(state, { isLoggedIn, nickname }) {
      state.isLoggedIn = isLoggedIn
      state.userNickname = nickname
      if (isLoggedIn) {
        localStorage.setItem('isLoggedIn', 'true')
        localStorage.setItem('userNickname', nickname)
      } else {
        localStorage.removeItem('isLoggedIn')
        localStorage.removeItem('userNickname')
      }
    },
    SET_PENDING_COMMENTS(state, count) {
      state.pendingComments = count
    }
  },
  actions: {
    login({ commit }, nickname) {
      commit('SET_LOGGED_IN', { isLoggedIn: true, nickname })
    },
    logout({ commit }) {
      commit('SET_LOGGED_IN', { isLoggedIn: false, nickname: '' })
    },
    updatePendingComments({ commit }, count) {
      commit('SET_PENDING_COMMENTS', count)
    }
  },
  getters: {
    isLoggedIn: (state) => state.isLoggedIn,
    userNickname: (state) => state.userNickname,
    pendingComments: (state) => state.pendingComments
  }
})
