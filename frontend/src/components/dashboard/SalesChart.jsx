import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';

export default function SalesChart({ startDate, endDate }) {
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  // Function to get auth headers
  const getAuthHeaders = () => {
    const token = localStorage.getItem('authToken') || sessionStorage.getItem('authToken');
    if (token) {
      return {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      };
    }
    return {
      'Content-Type': 'application/json'
    };
  };

  useEffect(() => {
    if (startDate && endDate) {
      console.log('Fetching data for:', startDate, 'to', endDate);

      setLoading(true);
      setError(null);
      
      // Add auth headers to the request
      axios.get(`http://localhost:8080/api/orders/sales-per-day?start=${startDate}&end=${endDate}`, {
        headers: getAuthHeaders()
      })
        .then(res => {
          console.log('API Response:', res.data);
          
          // Check if data is an array, if not, handle different response formats
          let salesData = [];
          
          if (Array.isArray(res.data)) {
            // Handle SalesPerDayDTO format from backend
            salesData = res.data.map(item => ({
              saleDate: item.date || item.saleDate || item.day, // Handle different field names
              totalSales: parseFloat(item.totalSales || item.amount || item.sales || 0)
            }));
          } else if (res.data && typeof res.data === 'object') {
            // If the response is an object with dates as keys
            salesData = Object.entries(res.data).map(([date, sales]) => ({
              saleDate: date,
              totalSales: parseFloat(sales) || 0
            }));
          }
          
          console.log('Processed sales data:', salesData);
          setData(salesData);
          setLoading(false);
        })
        .catch(err => {
          console.error('API Error:', err);
          console.error('Error status:', err.response?.status);
          console.error('Error data:', err.response?.data);
          
          if (err.response?.status === 403) {
            setError('Accès refusé. Vous devez être administrateur.');
          } else if (err.response?.status === 401) {
            setError('Non authentifié. Veuillez vous reconnecter.');
          } else {
            setError('Erreur lors du chargement des données');
          }
          setLoading(false);
        });
    } else {
      // Reset data when dates are not provided
      setData([]);
    }
  }, [startDate, endDate]);

  // Safe calculation of total sales
  const totalSalesAll = Array.isArray(data) ? data.reduce((sum, d) => {
    const sales = parseFloat(d.totalSales) || 0;
    return sum + sales;
  }, 0) : 0;

  if (loading) {
    return (
      <div className="bg-white mt-4 p-4 shadow rounded-xl">
        <h2 className="text-lg font-semibold mb-4">Évolution des ventes</h2>
        <div className="h-64 flex items-center justify-center">
          <div className="flex flex-col items-center">
            <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600 mb-2"></div>
            <p className="text-gray-500">Chargement des données...</p>
          </div>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-white mt-4 p-4 shadow rounded-xl">
        <h2 className="text-lg font-semibold mb-4">Évolution des ventes</h2>
        <div className="h-64 flex items-center justify-center">
          <div className="text-center">
            <p className="text-red-500 mb-2">{error}</p>
            <button 
              onClick={() => {
                if (startDate && endDate) {
                  setError(null);
                  setLoading(true);
                  // Retry the request
                  axios.get(`http://localhost:8080/api/orders/sales-per-day?start=${startDate}&end=${endDate}`, {
                    headers: getAuthHeaders()
                  })
                    .then(res => {
                      console.log('Retry - API Response:', res.data);
                      let salesData = [];
                      
                      if (Array.isArray(res.data)) {
                        salesData = res.data;
                      } else if (res.data && typeof res.data === 'object') {
                        salesData = Object.entries(res.data).map(([date, sales]) => ({
                          saleDate: date,
                          totalSales: parseFloat(sales) || 0
                        }));
                      }
                      
                      setData(salesData);
                      setLoading(false);
                    })
                    .catch(retryErr => {
                      console.error('Retry failed:', retryErr);
                      setError('Erreur lors du rechargement des données');
                      setLoading(false);
                    });
                }
              }}
              className="bg-blue-500 hover:bg-blue-600 text-white px-4 py-2 rounded text-sm"
            >
              Réessayer
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="bg-white mt-4 p-4 shadow rounded-xl">
      <h2 className="text-lg font-semibold mb-4">
        Évolution des ventes {startDate && endDate && `(${startDate} au ${endDate})`}
      </h2>

      <p className="text-sm text-gray-500 mb-2">
        Total des ventes : <span className="font-bold text-gray-900">{totalSalesAll.toFixed(2)} TND</span>
      </p>

      {/* Debug info in development */}
      {process.env.NODE_ENV === 'development' 
        // <div className="mb-4 p-2 bg-gray-100 rounded text-xs">
        //   <p><strong>Debug:</strong></p>
        //   <p>Data length: {Array.isArray(data) ? data.length : 'Not array'}</p>
        //   <p>Data type: {typeof data}</p>
        //   <p>Sample data: {JSON.stringify(data?.slice(0, 2))}</p>
        // </div>
      }

      {Array.isArray(data) && data.length > 0 ? (
        <ResponsiveContainer width="100%" height={300}>
          <LineChart data={data} margin={{ top: 5, right: 30, left: 20, bottom: 5 }}>
            <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
            <XAxis 
              dataKey="saleDate" 
              tick={{ fontSize: 12 }}
              angle={-45}
              textAnchor="end"
              height={80}
            />
            <YAxis 
              tick={{ fontSize: 12 }}
              tickFormatter={(value) => `${value} TND`}
            />
            <Tooltip 
              formatter={(value, name) => [`${parseFloat(value).toFixed(2)} TND`, 'Ventes']}
              labelFormatter={(label) => `Date: ${label}`}
            />
            <Line 
              type="monotone" 
              dataKey="totalSales" 
              stroke="#3B82F6" 
              strokeWidth={3}
              dot={{ fill: '#3B82F6', strokeWidth: 2, r: 4 }}
              activeDot={{ r: 6, stroke: '#3B82F6', strokeWidth: 2 }}
            />
          </LineChart>
        </ResponsiveContainer>
      ) : (
        <div className="h-64 flex items-center justify-center border-2 border-dashed border-gray-200 rounded">
          <div className="text-center">
            <p className="text-gray-500 mb-2">Aucune donnée disponible pour cette période</p>
            <p className="text-sm text-gray-400">
              {!startDate || !endDate ? 'Veuillez sélectionner une période' : 'Aucune vente trouvée'}
            </p>
          </div>
        </div>
      )}
    </div>
  );
}