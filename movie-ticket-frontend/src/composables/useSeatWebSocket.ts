import { ref, onMounted, onUnmounted } from 'vue'
import SockJS from 'sockjs-client'
import { Stomp, CompatClient, IMessage } from '@stomp/stompjs'

export interface SeatStatusMessage {
  scheduleId: number
  type: string
  seatIds: number[]
  status: number
  message: string
  timestamp: number
}

export function useSeatWebSocket(scheduleId: number) {
  const connected = ref(false)
  const lastMessage = ref<SeatStatusMessage | null>(null)
  let stompClient: CompatClient | null = null

  const connect = (onMessage: (message: SeatStatusMessage) => void) => {
    const socket = new SockJS('http://localhost:8080/ws')
    stompClient = Stomp.over(socket)

    stompClient.connect(
      {},
      () => {
        connected.value = true
        console.log('WebSocket connected')

        stompClient?.subscribe(`/topic/schedule/${scheduleId}`, (message: IMessage) => {
          const body: SeatStatusMessage = JSON.parse(message.body)
          lastMessage.value = body
          onMessage(body)
        })
      },
      (error: any) => {
        console.error('WebSocket connection error:', error)
        connected.value = false
      }
    )
  }

  const disconnect = () => {
    if (stompClient) {
      stompClient.disconnect(() => {
        connected.value = false
        console.log('WebSocket disconnected')
      })
    }
  }

  return {
    connected,
    lastMessage,
    connect,
    disconnect
  }
}

export function useSeatStatusSync(
  scheduleId: number,
  onSeatUpdate: (message: SeatStatusMessage) => void
) {
  const { connected, connect, disconnect } = useSeatWebSocket(scheduleId)

  onMounted(() => {
    connect(onSeatUpdate)
  })

  onUnmounted(() => {
    disconnect()
  })

  return {
    connected
  }
}
