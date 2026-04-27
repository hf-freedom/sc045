import React, { useEffect, useState } from 'react';
import {
  Card,
  Table,
  Tag,
  Button,
  Modal,
  Form,
  Input,
  Select,
  Switch,
  InputNumber,
  message,
  Space,
  Descriptions
} from 'antd';
import {
  PlusOutlined,
  EditOutlined,
  EyeOutlined,
  CheckOutlined,
  CloseOutlined,
  ReloadOutlined
} from '@ant-design/icons';
import { complaintApi, orderApi } from '../utils/api';

const { TextArea } = Input;

const Complaints = () => {
  const [complaints, setComplaints] = useState([]);
  const [loading, setLoading] = useState(false);
  const [detailModalVisible, setDetailModalVisible] = useState(false);
  const [handleModalVisible, setHandleModalVisible] = useState(false);
  const [createModalVisible, setCreateModalVisible] = useState(false);
  const [selectedComplaint, setSelectedComplaint] = useState(null);
  const [orders, setOrders] = useState([]);
  const [form] = Form.useForm();
  const [handleForm] = Form.useForm();
  const [createForm] = Form.useForm();

  const statusMap = {
    PENDING: { color: 'orange', text: '待处理' },
    UNDER_REVIEW: { color: 'blue', text: '审核中' },
    RESOLVED: { color: 'green', text: '已解决' },
    REJECTED: { color: 'gray', text: '已驳回' },
  };

  const typeOptions = [
    { value: '服务质量', label: '服务质量' },
    { value: '服务态度', label: '服务态度' },
    { value: '迟到早退', label: '迟到早退' },
    { value: '损坏物品', label: '损坏物品' },
    { value: '额外收费', label: '额外收费' },
    { value: '其他', label: '其他' },
  ];

  const fetchComplaints = async () => {
    setLoading(true);
    try {
      const result = await complaintApi.getAll();
      setComplaints((result.data || []).reverse());
    } catch (error) {
      message.error('获取投诉列表失败：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const fetchOrders = async () => {
    try {
      const result = await orderApi.getAll();
      setOrders(result.data || []);
    } catch (error) {
      console.error('获取订单列表失败', error);
    }
  };

  useEffect(() => {
    fetchComplaints();
    fetchOrders();
  }, []);

  const handleViewDetail = (record) => {
    setSelectedComplaint(record);
    setDetailModalVisible(true);
  };

  const openHandleModal = (record) => {
    setSelectedComplaint(record);
    handleForm.resetFields();
    handleForm.setFieldsValue({
      refundRequired: false,
      workerPenalty: false,
    });
    setHandleModalVisible(true);
  };

  const openCreateModal = () => {
    createForm.resetFields();
    setCreateModalVisible(true);
  };

  const handleReject = async (record) => {
    try {
      await complaintApi.reject(record.id, '投诉不成立');
      message.success('已驳回投诉');
      fetchComplaints();
    } catch (error) {
      message.error('操作失败：' + error.message);
    }
  };

  const handleCreateSubmit = async (values) => {
    try {
      const order = orders.find((o) => o.id === values.orderId);
      await complaintApi.create({
        ...values,
        userName: order?.userName,
      });
      message.success('投诉提交成功');
      setCreateModalVisible(false);
      fetchComplaints();
    } catch (error) {
      message.error('提交失败：' + error.message);
    }
  };

  const handleSubmit = async (values) => {
    try {
      await complaintApi.handle(selectedComplaint.id, values);
      message.success('投诉处理完成');
      setHandleModalVisible(false);
      fetchComplaints();
    } catch (error) {
      message.error('处理失败：' + error.message);
    }
  };

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      key: 'id',
      width: 60,
    },
    {
      title: '订单号',
      dataIndex: 'orderNo',
      key: 'orderNo',
      width: 180,
    },
    {
      title: '投诉类型',
      dataIndex: 'type',
      key: 'type',
      width: 100,
      render: (type) => <Tag color="blue">{type}</Tag>,
    },
    {
      title: '投诉内容',
      dataIndex: 'content',
      key: 'content',
      ellipsis: true,
    },
    {
      title: '投诉人',
      dataIndex: 'userName',
      key: 'userName',
      width: 100,
    },
    {
      title: '被投诉人',
      dataIndex: 'serviceWorkerName',
      key: 'serviceWorkerName',
      width: 100,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      width: 100,
      render: (status) => {
        const info = statusMap[status] || { color: 'default', text: status };
        return <Tag color={info.color}>{info.text}</Tag>;
      },
    },
    {
      title: '退款金额',
      dataIndex: 'refundAmount',
      key: 'refundAmount',
      width: 100,
      render: (amount) => (amount ? `¥${amount}` : '-'),
    },
    {
      title: '创建时间',
      dataIndex: 'createTime',
      key: 'createTime',
      width: 160,
    },
    {
      title: '操作',
      key: 'action',
      width: 200,
      render: (_, record) => (
        <Space>
          <Button type="link" icon={<EyeOutlined />} onClick={() => handleViewDetail(record)}>
            详情
          </Button>
          {record.status === 'PENDING' && (
            <>
              <Button type="link" icon={<CheckOutlined />} onClick={() => openHandleModal(record)}>
                处理
              </Button>
              <Button type="link" danger icon={<CloseOutlined />} onClick={() => handleReject(record)}>
                驳回
              </Button>
            </>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div>
      <Card
        title="投诉管理"
        extra={
          <Space>
            <Button icon={<ReloadOutlined />} onClick={fetchComplaints} loading={loading}>
              刷新
            </Button>
            <Button type="primary" icon={<PlusOutlined />} onClick={openCreateModal}>
              新增投诉
            </Button>
          </Space>
        }
      >
        <Table
          columns={columns}
          dataSource={complaints}
          rowKey="id"
          loading={loading}
          pagination={{
            pageSize: 10,
            showTotal: (total) => `共 ${total} 条记录`,
          }}
          scroll={{ x: 1300 }}
        />
      </Card>

      <Modal
        title="新增投诉"
        open={createModalVisible}
        onOk={() => createForm.submit()}
        onCancel={() => setCreateModalVisible(false)}
        width={600}
      >
        <Form form={createForm} layout="vertical" onFinish={handleCreateSubmit}>
          <Form.Item
            name="orderId"
            label="选择订单"
            rules={[{ required: true, message: '请选择订单' }]}
          >
            <Select placeholder="请选择要投诉的订单" allowClear>
              {orders
                .filter((o) => ['COMPLETED', 'IN_SERVICE', 'PENDING_CONFIRM'].includes(o.status))
                .map((order) => (
                  <Select.Option key={order.id} value={order.id}>
                    {order.orderNo} - {order.serviceItemName}
                  </Select.Option>
                ))}
            </Select>
          </Form.Item>
          <Form.Item
            name="type"
            label="投诉类型"
            rules={[{ required: true, message: '请选择投诉类型' }]}
          >
            <Select placeholder="请选择投诉类型" options={typeOptions} />
          </Form.Item>
          <Form.Item
            name="content"
            label="投诉内容"
            rules={[{ required: true, message: '请输入投诉内容' }]}
          >
            <TextArea rows={4} placeholder="请详细描述投诉内容" />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="投诉详情"
        open={detailModalVisible}
        onOk={() => setDetailModalVisible(false)}
        onCancel={() => setDetailModalVisible(false)}
        width={600}
        footer={null}
      >
        {selectedComplaint && (
          <Descriptions bordered column={2}>
            <Descriptions.Item label="投诉ID" span={2}>
              {selectedComplaint.id}
            </Descriptions.Item>
            <Descriptions.Item label="关联订单">
              {selectedComplaint.orderNo}
            </Descriptions.Item>
            <Descriptions.Item label="投诉状态">
              <Tag color={statusMap[selectedComplaint.status]?.color || 'default'}>
                {statusMap[selectedComplaint.status]?.text || selectedComplaint.status}
              </Tag>
            </Descriptions.Item>
            <Descriptions.Item label="投诉类型">
              {selectedComplaint.type}
            </Descriptions.Item>
            <Descriptions.Item label="投诉人">
              {selectedComplaint.userName}
            </Descriptions.Item>
            <Descriptions.Item label="被投诉人">
              {selectedComplaint.serviceWorkerName}
            </Descriptions.Item>
            <Descriptions.Item label="创建时间">
              {selectedComplaint.createTime}
            </Descriptions.Item>
            <Descriptions.Item label="投诉内容" span={2}>
              {selectedComplaint.content}
            </Descriptions.Item>
            {selectedComplaint.handleResult && (
              <Descriptions.Item label="处理结果" span={2}>
                {selectedComplaint.handleResult}
              </Descriptions.Item>
            )}
            {selectedComplaint.refundAmount && (
              <Descriptions.Item label="退款金额">
                ¥{selectedComplaint.refundAmount}
              </Descriptions.Item>
            )}
            {selectedComplaint.penaltyAmount && (
              <Descriptions.Item label="处罚金额">
                ¥{selectedComplaint.penaltyAmount}
              </Descriptions.Item>
            )}
          </Descriptions>
        )}
      </Modal>

      <Modal
        title="处理投诉"
        open={handleModalVisible}
        onOk={() => handleForm.submit()}
        onCancel={() => setHandleModalVisible(false)}
        width={600}
      >
        <Form form={handleForm} layout="vertical" onFinish={handleSubmit}>
          <Form.Item
            name="handleResult"
            label="处理结果"
            rules={[{ required: true, message: '请输入处理结果' }]}
          >
            <TextArea rows={3} placeholder="请输入处理结果" />
          </Form.Item>
          <Form.Item
            name="handlerName"
            label="处理人"
          >
            <Input placeholder="请输入处理人姓名" />
          </Form.Item>
          <Form.Item
            name="refundRequired"
            label="是否需要退款"
            valuePropName="checked"
          >
            <Switch checkedChildren="是" unCheckedChildren="否" />
          </Form.Item>
          <Form.Item
            name="refundAmount"
            label="退款金额（元）"
            dependencies={['refundRequired']}
          >
            <InputNumber
              style={{ width: '100%' }}
              min={0}
              precision={2}
              placeholder="请输入退款金额"
            />
          </Form.Item>
          <Form.Item
            name="workerPenalty"
            label="是否对服务人员处罚"
            valuePropName="checked"
          >
            <Switch checkedChildren="是" unCheckedChildren="否" />
          </Form.Item>
          <Form.Item
            name="penaltyAmount"
            label="处罚金额（元）"
            dependencies={['workerPenalty']}
          >
            <InputNumber
              style={{ width: '100%' }}
              min={0}
              precision={2}
              placeholder="请输入处罚金额"
            />
          </Form.Item>
          <Form.Item
            name="remark"
            label="备注"
          >
            <TextArea rows={2} placeholder="请输入备注信息" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Complaints;
