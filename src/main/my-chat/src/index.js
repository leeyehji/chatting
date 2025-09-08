import React from 'react';
import ReactDOM from 'react-dom/client';
import { BrowserRouter, Routes, Route } from "react-router-dom";
import './index.css';
import App from './App';
import Chat from "./component/Chat";
import SignUp from "./component/SignUp";

const root = ReactDOM.createRoot(document.getElementById('root'));
root.render(
    <BrowserRouter>
        <Routes>
            <Route path="/" element={<App />} />
            <Route path="/chat" element={<Chat />} />
            <Route path="/signup" element={<SignUp />} />
        </Routes>
    </BrowserRouter>
);

