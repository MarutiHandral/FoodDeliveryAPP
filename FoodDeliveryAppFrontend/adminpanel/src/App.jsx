import { useState } from "react";
import { Routes } from "react-router-dom";
import { Route } from "react-router-dom";
import MenuBar from "./components/MenuBar/MenuBar";
import SideBar from "./components/SideBar/SideBar";
import AddFood from "./pages/AddFood/AddFood";
import ListFood from "./pages/ListFood/ListFood";
import Orders from "./pages/Orders/Orders";

const App = () => {
  const [sidebarVisible, setSidebarVisible] = useState(true);

  const toggleSidebar = () => {
    setSidebarVisible(!sidebarVisible);
  };
  return (
    <div className="d-flex" id="wrapper">
      <SideBar sidebarVisible={sidebarVisible} />
      <div id="page-content-wrapper">
        <MenuBar toggleSidebar={toggleSidebar} />
        <div className="container-fluid">
          <Routes>
            <Route path="/add" element={<AddFood />} />
            <Route path="/list" element={<ListFood />} />
            <Route path="/Orders" element={<Orders />} />
            <Route path="/" element={<ListFood />} />
          </Routes>
        </div>
      </div>
    </div>
  );
};

export default App;
