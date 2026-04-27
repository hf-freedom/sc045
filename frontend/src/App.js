import React, { useState } from 'react';
import { Layout, Menu } from 'antd';
import {
  HomeOutlined,
  CalendarOutlined,
  TeamOutlined,
  FileTextOutlined,
  BugOutlined,
  MoneyCollectOutlined,
  DashboardOutlined
} from '@ant-design/icons';
import { Routes, Route, useNavigate, useLocation } from 'react-router-dom';
import Dashboard from './pages/Dashboard';
import ServiceItems from './pages/ServiceItems';
import ServiceWorkers from './pages/ServiceWorkers';
import Orders from './pages/Orders';
import Complaints from './pages/Complaints';
import Settlements from './pages/Settlements';
import Reservation from './pages/Reservation';

const { Header, Content } = Layout;

const App = () => {
  const navigate = useNavigate();
  const location = useLocation();

  const menuItems = [
    {
      key: '/',
      icon: <DashboardOutlined />,
      label: '数据统计',
    },
    {
      key: '/reservation',
      icon: <CalendarOutlined />,
      label: '预约服务',
    },
    {
      key: '/orders',
      icon: <FileTextOutlined />,
      label: '订单管理',
    },
    {
      key: '/service-items',
      icon: <HomeOutlined />,
      label: '服务项目',
    },
    {
      key: '/service-workers',
      icon: <TeamOutlined />,
      label: '服务人员',
    },
    {
      key: '/complaints',
      icon: <BugOutlined />,
      label: '投诉管理',
    },
    {
      key: '/settlements',
      icon: <MoneyCollectOutlined />,
      label: '结算管理',
    },
  ];

  const handleMenuClick = (e) => {
    navigate(e.key);
  };

  const getSelectedKey = () => {
    const path = location.pathname;
    if (path === '/') return '/';
    if (path.startsWith('/reservation')) return '/reservation';
    if (path.startsWith('/orders')) return '/orders';
    if (path.startsWith('/service-items')) return '/service-items';
    if (path.startsWith('/service-workers')) return '/service-workers';
    if (path.startsWith('/complaints')) return '/complaints';
    if (path.startsWith('/settlements')) return '/settlements';
    return '/';
  };

  return (
    <Layout>
      <Header
        style={{
          position: 'sticky',
          top: 0,
          zIndex: 1,
          width: '100%',
          display: 'flex',
          alignItems: 'center',
          padding: '0 24px',
        }}
      >
        <div className="logo">家政服务系统</div>
        <Menu
          theme="dark"
          mode="horizontal"
          selectedKeys={[getSelectedKey()]}
          items={menuItems}
          onClick={handleMenuClick}
          style={{
            flex: 1,
            minWidth: 0,
            borderBottom: 'none',
          }}
        />
      </Header>
      <Layout>
        <Content className="site-layout-content">
          <Routes>
            <Route path="/" element={<Dashboard />} />
            <Route path="/reservation" element={<Reservation />} />
            <Route path="/orders" element={<Orders />} />
            <Route path="/service-items" element={<ServiceItems />} />
            <Route path="/service-workers" element={<ServiceWorkers />} />
            <Route path="/complaints" element={<Complaints />} />
            <Route path="/settlements" element={<Settlements />} />
          </Routes>
        </Content>
      </Layout>
    </Layout>
  );
};

export default App;
