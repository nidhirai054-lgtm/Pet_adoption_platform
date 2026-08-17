import { useState, useRef, useEffect } from 'react'
import axios from 'axios'

const FAQS = {
  'how to adopt': 'To adopt a pet: 1) Browse available pets, 2) Click on a pet you like, 3) Submit an adoption request, 4) Wait for shelter staff approval. 🐾',
  'what pets are available': 'You can browse all available pets on the Pets page. Filter by species, breed, or shelter to find your perfect match! 🐶🐱',
  'how long does adoption take': 'Adoption requests are typically reviewed within 2-5 business days. You will receive an email notification when your status changes.',
  'what is my role': 'There are 3 roles: ADOPTER (browse & adopt pets), SHELTER_STAFF (manage pets & shelters), and ADMIN (full access). Your role is shown in the top navbar.',
  'how to contact shelter': 'You can find shelter contact details on the Shelters page. Click on any shelter to view their phone number and address.',
  'payment': 'Payments are processed securely through our billing service. You can view your payment history in the Adoptions section.',
  'forgot password': 'Password reset is available via OTP. Use the "Forgot Password" option on the login page and enter your registered email.',
  'hello': 'Hello! 👋 I\'m PetBot, your adoption assistant. How can I help you today?',
  'hi': 'Hi there! 🐾 I\'m PetBot. Ask me anything about pet adoption!',
  'help': 'I can help you with: adoption process, available pets, shelter info, roles & permissions, payments, and more. What do you need?',
}

function getBotResponse(message) {
  const lower = message.toLowerCase()
  for (const [key, value] of Object.entries(FAQS)) {
    if (lower.includes(key)) return value
  }
  return null
}

export default function Chatbot() {
  const [open, setOpen] = useState(false)
  const [messages, setMessages] = useState([
    { from: 'bot', text: 'Hi! 🐾 I\'m PetBot. Ask me anything about pet adoption!' }
  ])
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)
  const bottomRef = useRef(null)

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  const sendMessage = async () => {
    if (!input.trim()) return
    const userMsg = input.trim()
    setInput('')
    setMessages(prev => [...prev, { from: 'user', text: userMsg }])
    setLoading(true)

    // Check local FAQs first
    const localResponse = getBotResponse(userMsg)
    if (localResponse) {
      setTimeout(() => {
        setMessages(prev => [...prev, { from: 'bot', text: localResponse }])
        setLoading(false)
      }, 500)
      return
    }

    // Call AI API (OpenAI compatible endpoint)
    try {
      const res = await axios.post(
        'https://api.openai.com/v1/chat/completions',
        {
          model: 'gpt-3.5-turbo',
          messages: [
            {
              role: 'system',
              content: 'You are PetBot, a helpful assistant for a pet adoption platform called PetAdopt. Help users with pet adoption queries, shelter info, and platform navigation. Keep responses concise and friendly.'
            },
            { role: 'user', content: userMsg }
          ],
          max_tokens: 150
        },
        {
          headers: {
            'Authorization': `Bearer ${import.meta.env.VITE_OPENAI_API_KEY}`,
            'Content-Type': 'application/json'
          }
        }
      )
      const botReply = res.data.choices[0].message.content
      setMessages(prev => [...prev, { from: 'bot', text: botReply }])
    } catch {
      setMessages(prev => [...prev, {
        from: 'bot',
        text: 'I\'m not sure about that. Try asking about: adoption process, available pets, shelters, roles, or payments. 🐾'
      }])
    } finally {
      setLoading(false)
    }
  }

  const handleKey = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault()
      sendMessage()
    }
  }

  return (
    <div className="fixed bottom-6 right-6 z-50">
      {/* Chat Window */}
      {open && (
        <div className="mb-3 w-80 bg-white rounded-2xl shadow-2xl border border-gray-200 flex flex-col overflow-hidden">
          {/* Header */}
          <div className="bg-indigo-600 text-white px-4 py-3 flex items-center justify-between">
            <div className="flex items-center gap-2">
              <span className="text-xl">🐾</span>
              <div>
                <p className="font-semibold text-sm">PetBot</p>
                <p className="text-xs text-indigo-200">Adoption Assistant</p>
              </div>
            </div>
            <button onClick={() => setOpen(false)} className="text-white hover:text-indigo-200 text-lg">✕</button>
          </div>

          {/* Messages */}
          <div className="flex-1 overflow-y-auto p-3 space-y-2 max-h-72 bg-gray-50">
            {messages.map((msg, i) => (
              <div key={i} className={`flex ${msg.from === 'user' ? 'justify-end' : 'justify-start'}`}>
                <div className={`max-w-[80%] px-3 py-2 rounded-xl text-sm ${
                  msg.from === 'user'
                    ? 'bg-indigo-600 text-white rounded-br-none'
                    : 'bg-white text-gray-700 border border-gray-200 rounded-bl-none shadow-sm'
                }`}>
                  {msg.text}
                </div>
              </div>
            ))}
            {loading && (
              <div className="flex justify-start">
                <div className="bg-white border border-gray-200 rounded-xl rounded-bl-none px-3 py-2 text-sm text-gray-400 shadow-sm">
                  Typing...
                </div>
              </div>
            )}
            <div ref={bottomRef} />
          </div>

          {/* Quick Suggestions */}
          <div className="px-3 py-2 bg-white border-t border-gray-100 flex gap-1 flex-wrap">
            {['How to adopt?', 'Available pets', 'My role'].map(s => (
              <button key={s} onClick={() => { setInput(s); }}
                className="text-xs bg-indigo-50 text-indigo-600 px-2 py-1 rounded-full hover:bg-indigo-100 transition">
                {s}
              </button>
            ))}
          </div>

          {/* Input */}
          <div className="p-3 bg-white border-t border-gray-100 flex gap-2">
            <input
              value={input}
              onChange={e => setInput(e.target.value)}
              onKeyDown={handleKey}
              placeholder="Ask me anything..."
              className="flex-1 border border-gray-300 rounded-lg px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-indigo-400"
            />
            <button onClick={sendMessage} disabled={loading || !input.trim()}
              className="bg-indigo-600 text-white px-3 py-2 rounded-lg hover:bg-indigo-700 transition disabled:opacity-50 text-sm">
              ➤
            </button>
          </div>
        </div>
      )}

      {/* Toggle Button */}
      <button
        onClick={() => setOpen(!open)}
        className="bg-indigo-600 text-white w-14 h-14 rounded-full shadow-lg hover:bg-indigo-700 transition flex items-center justify-center text-2xl"
      >
        {open ? '✕' : '🐾'}
      </button>
    </div>
  )
}
