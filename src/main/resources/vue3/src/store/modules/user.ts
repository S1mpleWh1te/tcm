import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
    state: () => ({
      user: '',
      account:'',
      token:'',
    }),
    actions: {
      setUser(val:string, account:string, token:string){
        this.user = val
        this.account = account;
        this.token = token;
      }
    },

    getters:{
        
    },

    persist:true
})