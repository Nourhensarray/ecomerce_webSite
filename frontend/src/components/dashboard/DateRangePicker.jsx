import React from 'react';

export default function DateRangePicker({ startDate, endDate, onChange }) {
  return (
    <div className="flex space-x-4 mb-4">
      <div>
        <label className="block text-sm text-gray-600">Date début</label>
        <input type="date" value={startDate} onChange={e => onChange("start", e.target.value)} className="border px-2 py-1 rounded" />
      </div>
      <div>
        <label className="block text-sm text-gray-600">Date fin</label>
        <input type="date" value={endDate} onChange={e => onChange("end", e.target.value)} className="border px-2 py-1 rounded" />
      </div>
    </div>
  );
}
