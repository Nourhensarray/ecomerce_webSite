import React, { useEffect, useState } from 'react';
import axios from 'axios';

export default function SalesCards({ startDate, endDate }) {
  const [stats, setStats] = useState({
    totalVentes: 0,
    nombreCommandes: 0,
    clientsUniques: 0,
    panierMoyen: 0
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    if (startDate && endDate) {
      console.log('📅 Fetching stats for:', startDate, 'to', endDate); 
      
      setLoading(true);
      setError(null);

      axios.get(`http://localhost:8080/api/orders/overview?start=${startDate}&end=${endDate}`)
        .then(res => {
          console.log('📊 Stats API Response:', res.data);
          setStats(res.data);
          setLoading(false);
        })
        .catch(err => {
          console.error('❌ Stats API Error:', err);
          setError('Erreur lors du chargement des statistiques');
          setLoading(false);
        });
    }
  }, [startDate, endDate]);

  if (error) {
    return (
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
        <div className="col-span-full bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded">
          {error}
        </div>
      </div>
    );
  }

  return (
    <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
      {/* Total Ventes Card */}
      <div className="bg-white shadow p-4 rounded-xl border border-gray-200">
        <div className="flex items-center justify-between">
          <div>
            <p className="text-gray-500 text-sm">Total Ventes</p>
            <p className="text-xl font-bold text-gray-900">
              {loading ? '...' : `${stats.totalVentes || 0} €`}
            </p>
          </div>
          <div className="p-3 rounded-full bg-blue-500 text-white">💰</div>
        </div>
        <p className="text-xs text-gray-400 mt-2">
          {startDate} au {endDate}
        </p>
      </div>

      {/* Commandes Card */}
      <div className="bg-white shadow p-4 rounded-xl border border-gray-200">
        <div className="flex items-center justify-between">
          <div>
            <p className="text-gray-500 text-sm">Commandes</p>
            <p className="text-xl font-bold text-gray-900">
              {loading ? '...' : (stats.nombreCommandes || 0)}
            </p>
          </div>
          <div className="p-3 rounded-full bg-green-500 text-white">📦</div>
        </div>
        <p className="text-xs text-gray-400 mt-2">
          {startDate} au {endDate}
        </p>
      </div>

      {/* Clients Card */}
      <div className="bg-white shadow p-4 rounded-xl border border-gray-200">
        <div className="flex items-center justify-between">
          <div>
            <p className="text-gray-500 text-sm">Clients</p>
            <p className="text-xl font-bold text-gray-900">
              {loading ? '...' : (stats.clientsUniques || 0)}
            </p>
          </div>
          <div className="p-3 rounded-full bg-purple-500 text-white">👥</div>
        </div>
        <p className="text-xs text-gray-400 mt-2">
          {startDate} au {endDate}
        </p>
      </div>

      {/* Panier Moyen Card */}
      <div className="bg-white shadow p-4 rounded-xl border border-gray-200">
        <div className="flex items-center justify-between">
          <div>
            <p className="text-gray-500 text-sm">Panier Moyen</p>
            <p className="text-xl font-bold text-gray-900">
              {loading ? '...' : `${stats.panierMoyen || 0} €`}
            </p>
          </div>
          <div className="p-3 rounded-full bg-yellow-500 text-white">📊</div>
        </div>
        <p className="text-xs text-gray-400 mt-2">
          {startDate} au {endDate}
        </p>
      </div>
    </div>
  );
}
