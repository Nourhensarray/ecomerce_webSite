import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';

export default function SalesChart({ startDate, endDate }) {
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (startDate && endDate) {
      console.log('Fetching data for:', startDate, 'to', endDate);

      setLoading(true);
      setError(null);

      axios.get(`http://localhost:8080/api/admin/stats/sales-per-day?start=${startDate}&end=${endDate}`)
        .then(res => {
          console.log('API Response:', res.data);
          setData(res.data);
          setLoading(false);
        })
        .catch(err => {
          console.error('API Error:', err);
          setError('Erreur lors du chargement des données');
          setLoading(false);
        });
    }
  }, [startDate, endDate]);

  const totalSalesAll = data.reduce((sum, d) => sum + d.totalSales, 0);

  if (loading) {
    return (
      <div className="bg-white mt-4 p-4 shadow rounded-xl">
        <h2 className="text-lg font-semibold mb-4">Évolution des ventes</h2>
        <div className="h-64 flex items-center justify-center">
          <p className="text-gray-500">Chargement des données...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-white mt-4 p-4 shadow rounded-xl">
        <h2 className="text-lg font-semibold mb-4">Évolution des ventes</h2>
        <div className="h-64 flex items-center justify-center">
          <p className="text-red-500">{error}</p>
        </div>
      </div>
    );
  }

  return (
    <div className="bg-white mt-4 p-4 shadow rounded-xl">
      <h2 className="text-lg font-semibold mb-4">
        Évolution des ventes ({startDate} au {endDate})
      </h2>

      <p className="text-sm text-gray-500 mb-2">
        Total des ventes : <span className="font-bold text-gray-900">{totalSalesAll.toFixed(2)} €</span>
      </p>

      {data.length > 0 ? (
        <ResponsiveContainer width="100%" height={300}>
          <LineChart data={data}>
            <CartesianGrid stroke="#eeeeeeff" />
            <XAxis dataKey="saleDate" />
            <YAxis />
            <Tooltip />
            <Line type="monotone" dataKey="totalSales" stroke="#8884d8" strokeWidth={2} />
          </LineChart>
        </ResponsiveContainer>
      ) : (
        <div className="h-64 flex items-center justify-center">
          <p className="text-gray-500">Aucune donnée disponible pour cette période</p>
        </div>
      )}
    </div>
  );
}
