// etsawer elli mouche aligne +logout page lazem tzid feha esm l user w ktiba


import React from "react";
import { ToastContainer } from "react-toastify";
import "react-toastify/dist/ReactToastify.css";
import './App.css';
import { BrowserRouter as Router, Routes, Route } from "react-router-dom";

// Components
import Header from './components/header.jsx'; 
import Footer from './components/footer.jsx';
import ThankYouPage from './components/ThankYouPage.jsx';
import Cart from './components/Cart.jsx';
import AboutPage from './components/aboutPage.jsx';  
import Contact from './components/contact.jsx'; 
import Product from './components/product.jsx';
import LogoutPage from "./components/LogoutPage.jsx";
import Shop from './components/shop.jsx';  
import CheckoutPage from './components/Payment.jsx';  
import SearchResults from './components/resultsearch.jsx'; 
import Blog from './components/blog.jsx'; 
import Home from './components/home.jsx';
import SignIn from './components/sign_inclient.jsx';              
import SignUp from './components/sign_upclient.jsx';  
import ForgotPassword from './components/ForgotPassword.jsx';
import ResetPassword from './components/ResetPassword.jsx';
import CartProvider from './components/CartContext.jsx';  
import { AuthProvider } from './components/AuthContext.jsx';

// Admin components
import AdminDashboard from './components/AdminDashboard.js';
import AdminProducts from './components/products/AdminProducts.jsx';
import ProductsList from './components/products/ProductsList.js';
import ProductForm from './components/products/ProductForm.jsx';
import OrderList from './components/orders/OrderList.jsx';
import Dashboard from './components/dashboard/Dashboard.jsx';

function App() {
  return (
    <AuthProvider>
      <CartProvider>
        <Router>
          <Header />
          <ToastContainer />
          <Routes>
            <Route path="/login" element={<SignIn />} />
            <Route path="/signup" element={<SignUp />} />
            <Route path="/forgot-password" element={<ForgotPassword />} />
            <Route path="/reset-password" element={<ResetPassword />} />
    <Route path="/thank-you" element={<ThankYouPage />} />
    <Route path="/AdminDashboard" element={<AdminDashboard />} />
    
            <Route path="/home" element={<Home />} />
            <Route path="/" element={<Home />} />
            <Route path="/aboutPage" element={<AboutPage />} />
            <Route path="/product/:id" element={<Product />} />
            <Route path="/contact" element={<Contact />} />
            <Route path="/checkout" element={<CheckoutPage />} />
            <Route path="/blog" element={<Blog />} />
            <Route path="/shop" element={<Shop />} />
            <Route path="/admin/products" element={<AdminProducts />} />
          <Route path="/admin/products/list" element={<ProductsList />} />
          <Route path="/admin/products/add" element={<ProductForm />} />
          <Route path="/admin/orders" element={<OrderList />} />
          <Route path="/admin/stats" element={<Dashboard />} /> 
            <Route path="/search" element={<SearchResults />} />
            <Route path="/cart" element={<Cart />} />
            <Route path="/logout" element={<LogoutPage />} />
          </Routes>
          <Footer />
        </Router>
      </CartProvider>
    </AuthProvider>
  );
}

export default App;
