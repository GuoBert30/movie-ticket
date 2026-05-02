import { defineStore } from 'pinia'
import { ref } from 'vue'
import { orderApi } from '@/api/order'
import type { Order, CreateOrderRequest } from '@/api/order'

export const useOrderStore = defineStore('order', () => {
  const currentOrder = ref<Order | null>(null)
  const paymentMethod = ref<string>('')

  const setCurrentOrder = (order: Order) => {
    currentOrder.value = order
  }

  const setPaymentMethod = (method: string) => {
    paymentMethod.value = method
  }

  const createOrder = async (data: CreateOrderRequest) => {
    const res = await orderApi.create(data)
    return res
  }

  const payOrder = async (orderNo: string, method: string) => {
    const res = await orderApi.pay(orderNo, method)
    return res
  }

  const getOrderDetail = async (orderId: number) => {
    const order = await orderApi.getDetail(orderId)
    setCurrentOrder(order)
    return order
  }

  const clearOrder = () => {
    currentOrder.value = null
    paymentMethod.value = ''
  }

  return {
    currentOrder,
    paymentMethod,
    setCurrentOrder,
    setPaymentMethod,
    createOrder,
    payOrder,
    getOrderDetail,
    clearOrder
  }
})
