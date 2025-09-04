import React, { useState } from 'react';
import SalesCards from './SalesCards';
import SalesChart from './SalesChart';

export default function Dashboard() {
  // Calculate default dates
  const today = new Date().toISOString().slice(0, 10);
  const sevenDaysAgo = new Date(Date.now() - 6 * 24 * 60 * 60 * 1000).toISOString().slice(0, 10);

  // State for managing selected dates
  const [dates, setDates] = useState({
    start: sevenDaysAgo,
    end: today
  });

  // Handle start date change
  const handleStartDateChange = (e) => {
    const value = e.target.value;
    setDates(prev => ({ ...prev, start: value }));
  };

  // Handle end date change
  const handleEndDateChange = (e) => {
    const value = e.target.value;
    setDates(prev => ({ ...prev, end: value }));
  };

  // Analyze button with validation
  const handleAnalyze = () => {
    // Check if both dates are provided
    if (!dates.start || !dates.end) {
      alert('Veuillez saisir les deux dates');
      return;
    }

    // Check if start date is before end date
    if (new Date(dates.start) > new Date(dates.end)) {
      alert('La date de début doit être antérieure à la date de fin');
      return;
    }

    // Log for debugging (optional)
    console.log('Analyzing data from', dates.start, 'to', dates.end);
    
    // Components will automatically re-render with new dates
    // You can add additional logic here if needed
  };

  // Reset to default 7-day range
  const handleReset = () => {
    setDates({
      start: sevenDaysAgo,
      end: today
    });
  };

  return (
    <div className="p-6 bg-gray-100 min-h-screen">
      {/* Page Header */}
      <h1 className="text-3xl font-bold mb-6 text-gray-800">
        Tableau de bord - Ventes
      </h1>
      
      {/* Sales Overview Cards */}
      <SalesCards startDate={dates.start} endDate={dates.end} />
      
      {/* Date Input Section */}
      <div className="bg-white p-6 rounded-lg shadow-md mb-6 border border-gray-200">
        <h3 className="text-lg font-semibold mb-4 text-gray-800">
          Sélectionner la période d'analyse
        </h3>
        
        {/* Date Input Fields and Buttons */}
        <div className="flex flex-wrap items-end gap-4">
          {/* Start Date Input */}
          <div className="flex flex-col">
            <label htmlFor="startDate" className="text-sm font-medium text-gray-700 mb-1">
              Date de début:
            </label>
            <input
              type="date"
              id="startDate"
              value={dates.start}
              onChange={handleStartDateChange}
              className="px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all duration-200"
            />
          </div>
          
          {/* End Date Input */}
          <div className="flex flex-col">
            <label htmlFor="endDate" className="text-sm font-medium text-gray-700 mb-1">
              Date de fin:
            </label>
            <input
              type="date"
              id="endDate"
              value={dates.end}
              onChange={handleEndDateChange}
              className="px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition-all duration-200"
            />
          </div>
          
          {/* Control Buttons */}
          <div className="flex gap-2">
            {/* Analyze Button */}
            <button
              onClick={handleAnalyze}
              className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2 transition-colors duration-200 font-medium"
            >
              Analyser
            </button>
            
            {/* Reset Button */}
            <button
              onClick={handleReset}
              className="px-4 py-2 bg-gray-600 text-white rounded-md hover:bg-gray-700 focus:outline-none focus:ring-2 focus:ring-gray-500 focus:ring-offset-2 transition-colors duration-200 font-medium"
            >
              Réinitialiser
            </button>
          </div>
        </div>
        
        {/* Display Selected Period */}
        <div className="mt-4 p-3 bg-gray-50 rounded-md border border-gray-200">
          <p className="text-sm text-gray-600">
            <span className="font-medium">Période sélectionnée:</span> du{' '}
            <span className="font-semibold text-blue-600">{dates.start}</span> au{' '}
            <span className="font-semibold text-blue-600">{dates.end}</span>
          </p>
        </div>
      </div>
      
      {/* Sales Chart with Selected Date Range */}
      <SalesChart startDate={dates.start} endDate={dates.end} />
    </div>
  );
}