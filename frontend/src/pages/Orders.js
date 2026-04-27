import React, { useEffect, useState } from 'react';
import {
  Card,
  Table,
  Tag,
  Button,
  Space,
  Modal,
  Form,
  Select,
  InputNumber,
  Input,
  Rate,
  message,
  Popconfirm,
  Descriptions
} from 'antd';
import {
  EyeOutlined,
  CheckOutlined,
  CloseOutlined,
  ClockCircleOutlined,
  HomeOutlined,
  DeleteOutlined
} from '@ant-design/icons';
import { orderApi, serviceWorkerApi } from '../utils/api';

const { TextArea } = Input;

const Orders = () => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(false);
  const [detailModalVisible, setDetailModalVisible] = useState(false);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [confirmForm] = Form.useForm();
  const [confirmModalVisible, setConfirmModalVisible] = useState(false);
  const [serviceWorkers, setServiceWorkers] = useState([]);

  const orderStatusMap = {
    PENDING_DISPATCH: { color: 'blue', text: '待派单' },
    PENDING_ACCEPT: { color: 'orange', text: '待接单' },
    PENDING_ARRIVAL: { color: 'gold', text: '待上门' },
    IN_SERVICE: { color: 'purple', text: '服务中' },
    PENDING_CONFIRM: { color: 'cyan', text: '待确认' },
    COMPLETED: { color: 'green', text: '已完成' },
    CANCELLED: { color: 'gray', text: '已取消' },
    DISPUTE: { color: 'red', text: '有投诉' },
  };

  const fetchOrders = async () => {
    setLoading(true);
    try {
      const result = await orderApi.getAll();
      setOrders((result.data || []).reverse());
    } catch (error) {
      message.error('获取订单列表失败：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const fetchServiceWorkers = async () => {
    try {
      const result = await serviceWorkerApi.getAll();
      setServiceWorkers(result.data || []);
    } catch (error) {
      console.error('获取服务人员列表失败', error);
    }
  };

  useEffect(() => {
    fetchOrders();
    fetchServiceWorkers();
    const interval = setInterval(fetchOrders, 30000);
    return () => clearInterval(interval);
  }, []);

  const handleViewDetail = (order) => {
    setSelectedOrder(order);
    setDetailModalVisible(true);
  };

  const handleAccept = async (order) => {
    if (!order.serviceWorkerId) {
      message.warning('该订单还未分配服务人员');
      return;
    }
    try {
      await orderApi.accept(order.id, order.serviceWorkerId);
      message.success('接单成功');
      fetchOrders();
    } catch (error) {
      message.error('接单失败：' + error.message);
    }
  };

  const handleArrive = async (order) => {
    try {
      await orderApi.arrive(order.id);
      message.success('已确认上门');
      fetchOrders();
    } catch (error) {
      message.error('确认上门失败：' + error.message);
    }
  };

  const openConfirmModal = (order) => {
    setSelectedOrder(order);
    confirmForm.setFieldsValue({
      actualDurationMinutes: order.baseDurationMinutes || 120,
      rating: 5,
    });
    setConfirmModalVisible(true);
  };

  const handleComplete = async (values) => {
    try {
      await orderApi.complete(selectedOrder.id, {
        actualDurationMinutes: values.actualDurationMinutes,
        rating: values.rating,
        comment: values.comment,
      });
      message.success('服务完成');
      setConfirmModalVisible(false);
      fetchOrders();
    } catch (error) {
      message.error('提交失败：' + error.message);
    }
  };

  const handleConfirm = async (order) => {
    try {
      await orderApi.confirm(order.id);
      message.success('订单已确认完成');
      fetchOrders();
    } catch (error) {
      message.error('确认失败：' + error.message);
    }
  };

  const handleCancel = async (order) => {
    try {
      await orderApi.cancel(order.id, { reason: '用户取消订单' });
      message.success('订单已取消');
      fetchOrders();
    } catch (error) {
      message.error('取消失败：' + error.message);
    }
  };

  const renderActionButtons = (order) => {
    const buttons = [];

    buttons.push(
      <Button key="view" type="link" icon={<EyeOutlined />} onClick={() => handleViewDetail(order)}>
        详情
      </Button>
    );

    if (order.status === 'PENDING_ACCEPT') {
      buttons.push(
        <Button key="accept" type="primary" icon={<CheckOutlined />} onClick={() => handleAccept(order)}>
          接单
        </Button>
      );
    }

    if (order.status === 'PENDING_ARRIVAL') {
      buttons.push(
        <Button key="arrive" type="primary" icon={<HomeOutlined />} onClick={() => handleArrive(order)}>
          确认上门
        </Button>
      );
    }

    if (order.status === 'IN_SERVICE') {
      buttons.push(
        <Button key="complete" type="primary" onClick={() => openConfirmModal(order)}>
          完成服务
        </Button>
      );
    }

    if (order.status === 'PENDING_CONFIRM') {
      buttons.push(
        <Button key="confirm" type="primary" icon={<CheckOutlined />} onClick={() => handleConfirm(order)}>
          确认完成
        </Button>
      );
    }

    if (['PENDING_DISPATCH', 'PENDING_ACCEPT', 'PENDING_ARRIVAL'].includes(order.status)) {
      buttons.push(
        <Popconfirm
          key="cancel-popconfirm"
          title="确定要取消订单吗？"
          onConfirm={() => handleCancel(order)}
          okText="确定"
          cancelText="取消"
        >
          <Button type="link" danger icon={<CloseOutlined />}>
            取消订单
          </Button>
        </Popconfirm>
      );
    }

    return <Space>{buttons}</Space>;
  };

  const columns = [
    {
      title: '订单号',
      dataIndex: 'orderNo',
      key: 'orderNo',
      width: 180,
    },
    {
      title: '服务项目',
      dataIndex: 'serviceItemName',
      key: 'serviceItemName',
    },
    {
      title: '服务人员',
      dataIndex: 'serviceWorkerName',
      key: 'serviceWorkerName',
      render: (text) => text || '未分配',
    },
    {
      title: '服务时间',
      dataIndex: 'serviceTime',
      key: 'serviceTime',
      width: 160,
    },
    {
      title: '金额',
      dataIndex: 'totalAmount',
      key: 'totalAmount',
      render: (amount, record) => (
        <div>
          <div>基础: ¥{record.basePrice}</div>
          {amount && amount !== record.basePrice && (
            <div style={{ color: '#ff4d4f' }}>总计: ¥{amount}</div>
          )}
        </div>
      ),
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        const info = orderStatusMap[status] || { color: 'default', text: status };
        return <Tag color={info.color}>{info.text}</Tag>;
      },
    },
    {
      title: '评分',
      dataIndex: 'rating',
      key: 'rating',
      render: (rating) => (rating ? <Rate disabled defaultValue={rating} /> : '-'),
    },
    {
      title: '操作',
      key: 'action',
      width: 280,
      render: (_, record) => renderActionButtons(record),
    },
  ];

  return (
    <div>
      <Card
        title="订单管理"
        extra={
          <Button type="primary" onClick={fetchOrders} loading={loading}>
            刷新
          </Button>
        }
      >
        <Table
          columns={columns}
          dataSource={orders}
          rowKey="id"
          loading={loading}
          pagination={{
            pageSize: 10,
            showTotal: (total) => `共 ${total} 条记录`,
            showSizeChanger: true,
            pageSizeOptions: ['10', '20', '50'],
          }}
          scroll={{ x: 1200 }}
        />
      </Card>

      <Modal
        title="订单详情"
        open={detailModalVisible}
        onOk={() => setDetailModalVisible(false)}
        onCancel={() => setDetailModalVisible(false)}
        width={700}
        footer={null}
      >
        {selectedOrder && (
          <Descriptions bordered column={2}>
            <Descriptions.Item label="订单号" span={2}>
              {selectedOrder.orderNo}
            </Descriptions.Item>
            <Descriptions.Item label="服务项目">
              {selectedOrder.serviceItemName}
            </Descriptions.Item>
            <Descriptions.Item label="订单状态">
              <Tag
                color={orderStatusMap[selectedOrder.status]?.color || 'default'}
              >
                {orderStatusMap[selectedOrder.status]?.text || selectedOrder.status}
              </Tag>
            </Descriptions.Item>
            <Descriptions.Item label="服务人员">
              {selectedOrder.serviceWorkerName || '未分配'}
            </Descriptions.Item>
            <Descriptions.Item label="服务人员电话">
              {selectedOrder.serviceWorkerPhone || '-'}
            </Descriptions.Item>
            <Descriptions.Item label="预约时间">
              {selectedOrder.serviceTime}
            </Descriptions.Item>
            <Descriptions.Item label="上门时间">
              {selectedOrder.arrivalTime || '-'}
            </Descriptions.Item>
            <Descriptions.Item label="服务地址">
              {selectedOrder.area} {selectedOrder.address}
            </Descriptions.Item>
            <Descriptions.Item label="联系人">
              {selectedOrder.userName} ({selectedOrder.userPhone})
            </Descriptions.Item>
            <Descriptions.Item label="基础价格">
              ¥{selectedOrder.basePrice}
            </Descriptions.Item>
            <Descriptions.Item label="基础时长">
              {selectedOrder.baseDurationMinutes}分钟
            </Descriptions.Item>
            <Descriptions.Item label="实际时长">
              {selectedOrder.actualDurationMinutes
                ? `${selectedOrder.actualDurationMinutes}分钟`
                : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="总金额">
              {selectedOrder.totalAmount ? `¥${selectedOrder.totalAmount}` : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="违约金">
              {selectedOrder.penaltyAmount
                ? `¥${selectedOrder.penaltyAmount}`
                : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="退款金额">
              {selectedOrder.refundAmount
                ? `¥${selectedOrder.refundAmount}`
                : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="用户评价" span={2}>
              {selectedOrder.rating ? (
                <div>
                  <Rate disabled defaultValue={selectedOrder.rating} />
                  <div style={{ marginTop: 8 }}>{selectedOrder.comment || '无评价内容'}</div>
                </div>
              ) : (
                '暂无评价'
              )}
            </Descriptions.Item>
            <Descriptions.Item label="创建时间">
              {selectedOrder.createTime}
            </Descriptions.Item>
            <Descriptions.Item label="更新时间">
              {selectedOrder.updateTime}
            </Descriptions.Item>
          </Descriptions>
        )}
      </Modal>

      <Modal
        title="完成服务确认"
        open={confirmModalVisible}
        onOk={() => confirmForm.submit()}
        onCancel={() => setConfirmModalVisible(false)}
      >
        <Form form={confirmForm} layout="vertical" onFinish={handleComplete}>
          <Form.Item
            name="actualDurationMinutes"
            label="实际服务时长（分钟）"
            rules={[{ required: true, message: '请输入实际服务时长' }]}
          >
            <InputNumber
              style={{ width: '100%' }}
              min={1}
              placeholder="请输入实际服务时长"
            />
          </Form.Item>
          <Form.Item name="rating" label="服务评分">
            <Rate />
          </Form.Item>
          <Form.Item name="comment" label="评价内容">
            <TextArea rows={3} placeholder="请输入评价内容（选填）" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Orders;
