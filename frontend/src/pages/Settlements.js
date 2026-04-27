import React, { useEffect, useState } from 'react';
import {
  Card,
  Table,
  Tag,
  Button,
  Modal,
  Form,
  Input,
  InputNumber,
  message,
  Space,
  Descriptions
} from 'antd';
import {
  EyeOutlined,
  CheckOutlined,
  EditOutlined,
  CloseOutlined,
  ReloadOutlined
} from '@ant-design/icons';
import { settlementApi } from '../utils/api';

const Settlements = () => {
  const [settlements, setSettlements] = useState([]);
  const [loading, setLoading] = useState(false);
  const [detailModalVisible, setDetailModalVisible] = useState(false);
  const [adjustModalVisible, setAdjustModalVisible] = useState(false);
  const [selectedSettlement, setSelectedSettlement] = useState(null);
  const [adjustForm] = Form.useForm();

  const statusMap = {
    PENDING: { color: 'orange', text: '待结算' },
    SETTLED: { color: 'green', text: '已结算' },
    ADJUSTED: { color: 'blue', text: '已调整' },
    CANCELLED: { color: 'gray', text: '已取消' },
  };

  const fetchSettlements = async () => {
    setLoading(true);
    try {
      const result = await settlementApi.getAll();
      setSettlements((result.data || []).reverse());
    } catch (error) {
      message.error('获取结算列表失败：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchSettlements();
  }, []);

  const handleViewDetail = (record) => {
    setSelectedSettlement(record);
    setDetailModalVisible(true);
  };

  const handleSettle = async (record) => {
    try {
      await settlementApi.settle(record.id);
      message.success('结算成功');
      fetchSettlements();
    } catch (error) {
      message.error('结算失败：' + error.message);
    }
  };

  const openAdjustModal = (record) => {
    setSelectedSettlement(record);
    adjustForm.resetFields();
    setAdjustModalVisible(true);
  };

  const handleCancel = async (record) => {
    try {
      await settlementApi.cancel(record.id, '用户取消');
      message.success('已取消结算单');
      fetchSettlements();
    } catch (error) {
      message.error('操作失败：' + error.message);
    }
  };

  const handleAdjust = async (values) => {
    try {
      await settlementApi.adjust(selectedSettlement.id, values.adjustmentAmount, values.reason);
      message.success('调整成功');
      setAdjustModalVisible(false);
      fetchSettlements();
    } catch (error) {
      message.error('调整失败：' + error.message);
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
      title: '结算单号',
      dataIndex: 'settlementNo',
      key: 'settlementNo',
      width: 180,
    },
    {
      title: '服务人员',
      dataIndex: 'serviceWorkerName',
      key: 'serviceWorkerName',
      width: 100,
    },
    {
      title: '订单数量',
      dataIndex: 'orderCount',
      key: 'orderCount',
      width: 80,
    },
    {
      title: '基础金额',
      dataIndex: 'baseAmount',
      key: 'baseAmount',
      width: 100,
      render: (amount) => `¥${amount}`,
    },
    {
      title: '超时金额',
      dataIndex: 'overtimeAmount',
      key: 'overtimeAmount',
      width: 100,
      render: (amount) => `¥${amount}`,
    },
    {
      title: '扣款金额',
      dataIndex: 'deductionAmount',
      key: 'deductionAmount',
      width: 100,
      render: (amount) => (
        <span style={{ color: '#ff4d4f' }}>¥{amount}</span>
      ),
    },
    {
      title: '结算金额',
      dataIndex: 'totalAmount',
      key: 'totalAmount',
      width: 100,
      render: (amount) => (
        <span style={{ fontWeight: 'bold', color: '#52c41a' }}>¥{amount}</span>
      ),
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
              <Button type="link" icon={<CheckOutlined />} onClick={() => handleSettle(record)}>
                结算
              </Button>
              <Button type="link" icon={<EditOutlined />} onClick={() => openAdjustModal(record)}>
                调整
              </Button>
              <Button type="link" danger icon={<CloseOutlined />} onClick={() => handleCancel(record)}>
                取消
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
        title="结算管理"
        extra={
          <Button icon={<ReloadOutlined />} onClick={fetchSettlements} loading={loading}>
            刷新
          </Button>
        }
      >
        <Table
          columns={columns}
          dataSource={settlements}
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
        title="结算单详情"
        open={detailModalVisible}
        onOk={() => setDetailModalVisible(false)}
        onCancel={() => setDetailModalVisible(false)}
        width={600}
        footer={null}
      >
        {selectedSettlement && (
          <Descriptions bordered column={2}>
            <Descriptions.Item label="结算单号" span={2}>
              {selectedSettlement.settlementNo}
            </Descriptions.Item>
            <Descriptions.Item label="服务人员">
              {selectedSettlement.serviceWorkerName}
            </Descriptions.Item>
            <Descriptions.Item label="状态">
              <Tag color={statusMap[selectedSettlement.status]?.color || 'default'}>
                {statusMap[selectedSettlement.status]?.text || selectedSettlement.status}
              </Tag>
            </Descriptions.Item>
            <Descriptions.Item label="订单数量">
              {selectedSettlement.orderCount}单
            </Descriptions.Item>
            <Descriptions.Item label="关联订单ID">
              {selectedSettlement.orderIds?.join(', ')}
            </Descriptions.Item>
            <Descriptions.Item label="基础金额">
              ¥{selectedSettlement.baseAmount}
            </Descriptions.Item>
            <Descriptions.Item label="超时金额">
              ¥{selectedSettlement.overtimeAmount}
            </Descriptions.Item>
            <Descriptions.Item label="扣款金额">
              <span style={{ color: '#ff4d4f' }}>¥{selectedSettlement.deductionAmount}</span>
            </Descriptions.Item>
            <Descriptions.Item label="结算金额">
              <span style={{ fontWeight: 'bold', color: '#52c41a', fontSize: 18 }}>
                ¥{selectedSettlement.totalAmount}
              </span>
            </Descriptions.Item>
            <Descriptions.Item label="创建时间">
              {selectedSettlement.createTime}
            </Descriptions.Item>
            <Descriptions.Item label="结算时间">
              {selectedSettlement.settleTime || '-'}
            </Descriptions.Item>
            {selectedSettlement.remark && (
              <Descriptions.Item label="备注" span={2}>
                {selectedSettlement.remark}
              </Descriptions.Item>
            )}
          </Descriptions>
        )}
      </Modal>

      <Modal
        title="调整结算单"
        open={adjustModalVisible}
        onOk={() => adjustForm.submit()}
        onCancel={() => setAdjustModalVisible(false)}
      >
        <Form form={adjustForm} layout="vertical" onFinish={handleAdjust}>
          <Form.Item
            name="adjustmentAmount"
            label="调整金额（元）"
            extra="正数表示扣款，负数表示补款"
            rules={[{ required: true, message: '请输入调整金额' }]}
          >
            <InputNumber
              style={{ width: '100%' }}
              precision={2}
              placeholder="请输入调整金额"
            />
          </Form.Item>
          <Form.Item
            name="reason"
            label="调整原因"
            rules={[{ required: true, message: '请输入调整原因' }]}
          >
            <Input.TextArea rows={3} placeholder="请输入调整原因" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Settlements;
