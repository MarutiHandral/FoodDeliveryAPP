import React from "react";
import { Link } from "react-router-dom";

const SideBar = ({ sidebarVisible }) => {
  return (
    <div
      className={`border-end bg-white ${sidebarVisible ? "" : "d-none"}`}
      id="sidebar-wrapper"
    >
      <div className="sidebar-heading border-bottom bg-light">
        <img
          width="38"
          height="38"
          src="https://img.icons8.com/external-ddara-lineal-color-ddara/64/external-food-delivery-delivery-services-ddara-lineal-color-ddara.png"
          alt="external-food-delivery-delivery-services-ddara-lineal-color-ddara"
        />
      </div>
      <div className="list-group list-group-flush">
        <Link
          className="list-group-item list-group-item-action list-group-item-light p-3"
          to="/add"
        >
          <i className="bi bi-plus me-2"></i> AddFood
        </Link>
        <Link
          className="list-group-item list-group-item-action list-group-item-light p-3"
          to="/list"
        >
          <i className="bi bi-list-ul me-2"></i> ListFoods
        </Link>
        <Link
          className="list-group-item list-group-item-action list-group-item-light p-3"
          to="/Orders"
        >
          <i className="bi bi-cart me-2"></i> Orders
        </Link>
      </div>
    </div>
  );
};

export default SideBar;
