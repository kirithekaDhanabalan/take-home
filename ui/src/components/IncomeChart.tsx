import { Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'

type ChartPoint = { label: string; gross: number }

function formatCurrency(currency: string, amount: number) {
  try {
    return new Intl.NumberFormat('en-IN', { style: 'currency', currency, maximumFractionDigits: 2 }).format(amount)
  } catch {
    return `${currency} ${amount.toFixed(2)}`
  }
}

function compactCurrency(currency: string, amount: number) {
  const compact = new Intl.NumberFormat('en-IN', { notation: 'compact', maximumFractionDigits: 1 }).format(amount)
  return `${currency === 'INR' ? '₹' : `${currency} `}${compact}`
}

export default function IncomeChart({ data, currency }: { data: ChartPoint[]; currency: string }) {
  return <div className="chart-wrap">
    <ResponsiveContainer width="100%" height="100%"><AreaChart data={data} margin={{ top: 12, right: 12, bottom: 0, left: 0 }}>
      <defs><linearGradient id="grossFill" x1="0" y1="0" x2="0" y2="1"><stop offset="0%" stopColor="#087f75" stopOpacity={0.23}/><stop offset="100%" stopColor="#087f75" stopOpacity={0.015}/></linearGradient></defs>
      <CartesianGrid vertical={false} stroke="#e8efec" strokeDasharray="3 5"/>
      <XAxis dataKey="label" tickLine={false} axisLine={false} tick={{ fill: '#74848a', fontSize: 11 }} minTickGap={24}/>
      <YAxis tickLine={false} axisLine={false} width={65} tick={{ fill: '#74848a', fontSize: 11 }} tickFormatter={value => compactCurrency(currency, Number(value) || 0)}/>
      <Tooltip formatter={value => formatCurrency(currency, Number(value) || 0)} labelStyle={{ color: '#172b3a' }} contentStyle={{ border: '1px solid #e1eae6', borderRadius: 9 }}/>
      <Area type="monotone" dataKey="gross" name="Gross earnings" stroke="#087f75" strokeWidth={2.5} fill="url(#grossFill)" activeDot={{ r: 5, fill: '#f28c45', stroke: 'white', strokeWidth: 2 }}/>
    </AreaChart></ResponsiveContainer>
  </div>
}
