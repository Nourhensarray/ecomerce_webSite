import { useState } from 'react';
import axios from 'axios';

function ProductForm({ product, onSave, onCancel }) {
  const [formData, setFormData] = useState(product || {
    name: "", 
    price: "", 
    detail: "", 
    img: "", 
    qtedispo: "",
    sizes: "", 
    type: "", 
    category: ""
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleChange = e => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
    // Clear error when user starts typing
    if (error) setError("");
  };

  const handleSubmit = e => {
    e.preventDefault();
    setLoading(true);
    setError("");
    
    // Prepare data with proper types
    const dataToSend = {
      ...formData,
      price: parseFloat(formData.price) || 0,
      qtedispo: parseInt(formData.qtedispo) || 0,
    };

    // Add ID only for updates
    if (formData.id) {
      dataToSend.id = formData.id;
    }
    
    const method = formData.id ? "put" : "post";
    const url = formData.id 
      ? `http://localhost:8080/api/products/${formData.id}` 
      : "http://localhost:8080/api/products";
      
    console.log("Sending data:", dataToSend); // For debugging
      
    axios[method](url, dataToSend)
      .then(response => {
        console.log("Success:", response.data);
        onSave();
        setLoading(false);
      })
      .catch(err => {
        console.error("Error saving product:", err);
        setLoading(false);
        
        // More detailed error handling
        if (err.response) {
          // Server responded with error status
          setError(`Erreur serveur: ${err.response.status} - ${err.response.data.message || 'Erreur inconnue'}`);
        } else if (err.request) {
          // Request was made but no response received
          setError("Impossible de contacter le serveur. Vérifiez votre connexion.");
        } else {
          // Something else happened
          setError("Erreur lors de l'enregistrement du produit");
        }
      });
  };

  return (
    <div className="max-w-2xl mx-auto p-6">
      <div className="bg-white rounded-lg shadow-md p-6">
        <div className="flex items-center justify-between mb-6">
          <h2 className="text-2xl font-bold text-gray-600">
            {formData.id ? 'Modifier le Produit' : 'Nouveau Produit'}
          </h2>
          <button
            onClick={onCancel}
            className="flex items-center text-gray-300 hover:text-gray-100 transition-colors duration-200"
          >
            <svg className="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
            </svg>
            Retour à la liste
          </button>
        </div>

        {/* Error Message */}
        {error && (
          <div className="mb-4 p-4 bg-red-100 border border-red-400 text-red-700 rounded">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Nom du produit *
            </label>
            <input 
              name="name" 
              placeholder="Nom du produit" 
              value={formData.name} 
              onChange={handleChange} 
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              required
            />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Prix (€) *
              </label>
              <input 
                name="price" 
                placeholder="0.00" 
                value={formData.price} 
                onChange={handleChange} 
                type="number" 
                step="0.01"
                min="0"
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                required
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Stock *
              </label>
              <input 
                name="qtedispo" 
                placeholder="0" 
                value={formData.qtedispo} 
                onChange={handleChange} 
                type="number" 
                min="0"
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                required
              />
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Catégorie *
            </label>
            <select 
              name="category" 
              value={formData.category} 
              onChange={handleChange}
              className="w-full px-3 py-2 border border-gray-300 rounded-md 
                            focus:outline-none focus:ring-2 focus:ring-blue-500 
                            focus:border-transparent text-gray-300 "
              required
            >
              <option value="">Sélectionner une catégorie</option>
              <option value="vetements">Vêtements</option>
              <option value="autre">Autre</option>
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Type
            </label>
            <input 
              name="type" 
              placeholder="Type de produit" 
              value={formData.type} 
              onChange={handleChange} 
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Tailles
            </label>
            <input 
              name="sizes" 
              placeholder="Ex: S, M, L, XL" 
              value={formData.sizes} 
              onChange={handleChange} 
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              URL de l'image
            </label>
            <input 
              name="img" 
              placeholder="https://example.com/image.jpg" 
              value={formData.img} 
              onChange={handleChange} 
              type="url"
              className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
            />
            {formData.img && (
              <div className="mt-3">
                <img 
                  src={formData.img} 
                  alt="Aperçu" 
                  className="w-24 h-24 object-cover rounded-md border border-gray-200"
                  onError={(e) => {
                    e.target.style.display = 'none';
                  }}
                />
              </div>
            )}
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Description
            </label>
            <textarea 
              name="detail" 
              placeholder="Description du produit..." 
              value={formData.detail} 
              onChange={handleChange} 
              rows="4"
              className="w-full px-3 py-2 border border-gray-300 rounded-md 
                            focus:outline-none focus:ring-2 focus:ring-blue-500 
                            focus:border-transparent text-white "
            />
          </div>

          {/* Buttons */}
          <div className="flex gap-3 pt-4">
            <button 
              type="submit" 
              disabled={loading}
              className="flex-1 bg-blue-600 text-white px-6 py-3 rounded-md hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2 transition-colors duration-200 font-medium disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {loading ? 'Enregistrement...' : (formData.id ? 'Mettre à jour' : 'Créer')}
            </button>
            
            <button 
              type="button" 
              onClick={onCancel}
              disabled={loading}
              className="flex-1 bg-gray-500 text-white px-6 py-3 rounded-md hover:bg-gray-600 focus:outline-none focus:ring-2 focus:ring-gray-400 focus:ring-offset-2 transition-colors duration-200 font-medium disabled:opacity-50 disabled:cursor-not-allowed"
            >
              Annuler
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default ProductForm;