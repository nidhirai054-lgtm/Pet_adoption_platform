export default function AdoptionStepper({ status }) {
  const steps = ['PENDING', 'APPROVED', 'COMPLETED']
  const rejectedOrCancelled = status === 'REJECTED' || status === 'CANCELLED'
  const currentIndex = steps.indexOf(status)

  return (
    <div className="flex items-center gap-2 my-4">
      {steps.map((step, i) => {
        const isActive = i <= currentIndex && !rejectedOrCancelled
        const isCurrent = step === status
        return (
          <div key={step} className="flex items-center gap-2">
            <div className={`flex flex-col items-center`}>
              <div className={`w-8 h-8 rounded-full flex items-center justify-center text-xs font-bold border-2
                ${isCurrent && !rejectedOrCancelled ? 'bg-indigo-600 text-white border-indigo-600' :
                  isActive ? 'bg-indigo-200 text-indigo-700 border-indigo-300' :
                  'bg-gray-100 text-gray-400 border-gray-300'}`}>
                {i + 1}
              </div>
              <span className="text-xs mt-1 text-gray-500">{step}</span>
            </div>
            {i < steps.length - 1 && (
              <div className={`h-1 w-10 rounded mb-4 ${i < currentIndex && !rejectedOrCancelled ? 'bg-indigo-400' : 'bg-gray-200'}`} />
            )}
          </div>
        )
      })}
      {rejectedOrCancelled && (
        <span className="ml-4 text-red-500 font-semibold text-sm">{status}</span>
      )}
    </div>
  )
}
