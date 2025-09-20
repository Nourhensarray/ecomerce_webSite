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
      console.log('📅 Fetching stats for:', startDate, 'to', endDate); 
      
      setLoading(true);
      setError(null);

      axios.get(`http://localhost:8080/api/orders/overview?start=${startDate}&end=${endDate}`, {
        headers: getAuthHeaders()
      })
        .then(res => {
          console.log('📊 Stats API Response:', res.data);
          console.log('📊 Stats API Response Type:', typeof res.data);
          
          // Handle different response formats
          let processedStats = {
            totalVentes: 0,
            nombreCommandes: 0,
            clientsUniques: 0,
            panierMoyen: 0
          };

          if (res.data && typeof res.data === 'object') {
            // Map backend response to frontend expected format
            processedStats = {
              totalVentes: parseFloat(res.data.totalVentes || res.data.totalSales || 0),
              nombreCommandes: parseInt(res.data.nombreCommandes || res.data.totalOrders || 0),
              clientsUniques: parseInt(res.data.clientsUniques || res.data.uniqueClients || 0),
              panierMoyen: parseFloat(res.data.panierMoyen || res.data.averageOrderValue || 0)
            };
          }

          console.log('📊 Processed stats:', processedStats);
          setStats(processedStats);
          setLoading(false);
        })
        .catch(err => {
          console.error('❌ Stats API Error:', err);
          console.error('❌ Error status:', err.response?.status);
          console.error('❌ Error data:', err.response?.data);
          
          if (err.response?.status === 403) {
            setError('Accès refusé. Vous devez être administrateur pour voir ces statistiques.');
          } else if (err.response?.status === 401) {
            setError('Non authentifié. Veuillez vous reconnecter.');
          } else {
            setError('Erreur lors du chargement des statistiques');
          }
          setLoading(false);
        });
    } else {
      // Reset stats when no dates are provided
      setStats({
        totalVentes: 0,
        nombreCommandes: 0,
        clientsUniques: 0,
        panierMoyen: 0
      });
    }
  }, [startDate, endDate]);

  const formatCurrency = (value) => {
    return new Intl.NumberFormat('fr-TN', {
      style: 'currency',
      currency: 'TND',
      minimumFractionDigits: 2
    }).format(value || 0);
  };

  const formatNumber = (value) => {
    return new Intl.NumberFormat('fr-FR').format(value || 0);
  };

  if (error) {
    return (
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
        <div className="col-span-full bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded">
          <div className="flex justify-between items-center">
            <span>{error}</span>
            <button 
              onClick={() => {
                if (startDate && endDate) {
                  setError(null);
                  setLoading(true);
                  // Retry the request
                  axios.get(`http://localhost:8080/api/orders/overview?start=${startDate}&end=${endDate}`, {
                    headers: getAuthHeaders()
                  })
                    .then(res => {
                      console.log('🔄 Retry - Stats API Response:', res.data);
                      let processedStats = {
                        totalVentes: 0,
                        nombreCommandes: 0,
                        clientsUniques: 0,
                        panierMoyen: 0
                      };

                      if (res.data && typeof res.data === 'object') {
                        processedStats = {
                          totalVentes: parseFloat(res.data.totalVentes || res.data.totalSales || 0),
                          nombreCommandes: parseInt(res.data.nombreCommandes || res.data.totalOrders || 0),
                          clientsUniques: parseInt(res.data.clientsUniques || res.data.uniqueClients || 0),
                          panierMoyen: parseFloat(res.data.panierMoyen || res.data.averageOrderValue || 0)
                        };
                      }

                      setStats(processedStats);
                      setLoading(false);
                    })
                    .catch(retryErr => {
                      console.error('🔄 Retry failed:', retryErr);
                      setError('Erreur lors du rechargement des statistiques');
                      setLoading(false);
                    });
                }
              }}
              className="bg-red-500 hover:bg-red-600 text-white px-3 py-1 rounded text-sm"
            >
              Réessayer
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
      {/* Debug info in development */}
      {process.env.NODE_ENV === 'development' 
        // <div className="col-span-full bg-gray-100 p-2 rounded text-xs">
        //   <p><strong>Debug Stats:</strong></p>
        //   <p>Total Ventes: {stats.totalVentes}</p>
        //   <p>Commandes: {stats.nombreCommandes}</p>
        //   <p>Clients: {stats.clientsUniques}</p>
        //   <p>Panier Moyen: {stats.panierMoyen}</p>
        // </div>
      }

      {/* Total Ventes Card */}
      <div className="bg-white shadow p-4 rounded-xl border border-gray-200">
        <div className="flex items-center justify-between">
          <div>
            <p className="text-gray-500 text-sm">Total Ventes</p>
            <p className="text-xl font-bold text-gray-900">
              {loading ? (
                <span className="animate-pulse">...</span>
              ) : (
                formatCurrency(stats.totalVentes)
              )}
            </p>
          </div>
          <div className="p-3 rounded-full bg-blue-500 text-white">
            <span role="img" aria-label="money">💰</span>
          </div>
        </div>
        <p className="text-xs text-gray-400 mt-2">
          {startDate && endDate ? `${startDate} au ${endDate}` : 'Sélectionnez une période'}
        </p>
      </div>

      {/* Commandes Card */}
      <div className="bg-white shadow p-4 rounded-xl border border-gray-200">
        <div className="flex items-center justify-between">
          <div>
            <p className="text-gray-500 text-sm">Commandes</p>
            <p className="text-xl font-bold text-gray-900">
              {loading ? (
                <span className="animate-pulse">...</span>
              ) : (
                formatNumber(stats.nombreCommandes)
              )}
            </p>
          </div>
          <div className="p-3 rounded-full bg-green-500 text-white">
            <span role="img" aria-label="package">📦</span>
          </div>
        </div>
        <p className="text-xs text-gray-400 mt-2">
          {startDate && endDate ? `${startDate} au ${endDate}` : 'Sélectionnez une période'}
        </p>
      </div>

      {/* Clients Card */}
      <div className="bg-white shadow p-4 rounded-xl border border-gray-200">
        <div className="flex items-center justify-between">
          <div>
            <p className="text-gray-500 text-sm">Clients</p>
            <p className="text-xl font-bold text-gray-900">
              {loading ? (
                <span className="animate-pulse">...</span>
              ) : (
                formatNumber(stats.clientsUniques)
              )}
            </p>
          </div>
          <div className="p-3 rounded-full bg-purple-500 text-white">
            <span role="img" aria-label="users">👥</span>
          </div>
        </div>
        <p className="text-xs text-gray-400 mt-2">
          {startDate && endDate ? `${startDate} au ${endDate}` : 'Sélectionnez une période'}
        </p>
      </div>

      {/* Panier Moyen Card */}
      <div className="bg-white shadow p-4 rounded-xl border border-gray-200">
        <div className="flex items-center justify-between">
          <div>
            <p className="text-gray-500 text-sm">Panier Moyen</p>
            <p className="text-xl font-bold text-gray-900">
              {loading ? (
                <span className="animate-pulse">...</span>
              ) : (
                formatCurrency(stats.panierMoyen)
              )}
            </p>
          </div>
          <div className="p-3 rounded-full bg-yellow-500 text-white">
            <span role="img" aria-label="chart">📊</span>
          </div>
        </div>
        <p className="text-xs text-gray-400 mt-2">
          {startDate && endDate ? `${startDate} au ${endDate}` : 'Sélectionnez une période'}
        </p>
      </div>
    </div>
  );
}