import ProductList from "./ProductsList";
import ProductForm from "./ProductForm";
import { useState } from "react";

function AdminProducts() {
  const [editingProduct, setEditingProduct] = useState(null);
  const [refreshKey, setRefreshKey] = useState(0);

  const handleEdit = (product) => {
    // Create a copy to avoid mutations
    setEditingProduct({ ...product });
  };

  const handleSave = () => {
    setEditingProduct(null);
    // Force refresh by changing the key
    setRefreshKey(prev => prev + 1);
  };

  const handleCancel = () => {
    setEditingProduct(null);
  };

  return (
    <div className="min-h-screen bg-gray-50">
      {!editingProduct ? (
        <div className="p-6">
          {/* Header Section */}
          <div className="bg-white rounded-lg shadow-md p-6 mb-6">
            <div className="flex items-center justify-between">
              <div>
                <h1 className="text-3xl font-bold text-gray-900">Gestion des Produits</h1>
                <p className="text-gray-600 mt-1">Gérez votre inventaire de produits</p>
              </div>
              <button 
                onClick={() => setEditingProduct({})} 
                className="flex items-center bg-blue-600 text-white px-6 py-3 rounded-lg hover:bg-blue-700 transition-colors duration-200 font-medium shadow-md"
              >
                <svg className="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
                </svg>
                Nouveau produit
              </button>
            </div>
          </div>
          
          {/* Product List */}
          <ProductList key={refreshKey} onEdit={handleEdit} />
        </div>
      ) : (
        <div className="p-6">
          {/* Form Header */}
          <div className="bg-white rounded-lg shadow-md p-4 mb-6">
            <div className="flex items-center">
              <button
                onClick={handleCancel}
                className="flex items-center text-gray-600 hover:text-gray-800 transition-colors duration-200 mr-4"
              >
                <svg className="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
                </svg>
                Retour à la liste
              </button>
              <div className="h-6 w-px bg-gray-300 mr-4"></div>
              <h1 className="text-2xl font-bold text-gray-900">
                {editingProduct.id ? 'Modifier le Produit' : 'Nouveau Produit'}
              </h1>
            </div>
          </div>
          
          {/* Product Form */}
          <ProductForm 
            product={editingProduct} 
            onSave={handleSave} 
            onCancel={handleCancel} 
          />
        </div>
      )}
    </div>
  );
}

export default AdminProducts;