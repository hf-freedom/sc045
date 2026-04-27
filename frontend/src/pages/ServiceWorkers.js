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
  Rate,
  message,
  Space,
  Descriptions
} from 'antd';
import {
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
  ReloadOutlined,
  EyeOutlined,
  StarOutlined
} from '@ant-design/icons';
import { serviceWorkerApi } from '../utils/api';

const ServiceWorkers = () => {
  const [workers, setWorkers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [detailModalVisible, setDetailModalVisible] = useState(false);
  const [editingWorker, setEditingWorker] = useState(null);
  const [selectedWorker, setSelectedWorker] = useState(null);
  const [form] = Form.useForm();

  const skillOptions = [
    { value: 'HOUSE_CLEANING', label: '家庭保洁' },
    { value: 'DEEP_CLEANING', label: '深度保洁' },
    { value: 'WINDOW_CLEANING', label: '擦玻璃' },
    { value: 'KITCHEN_CLEANING', label: '厨房清洁' },
    { value: 'BATHROOM_CLEANING', label: '卫生间清洁' },
    { value: 'LAUNDRY', label: '洗衣服务' },
    { value: 'COOKING', label: '做饭服务' },
    { value: 'CHILD_CARE', label: '育儿服务' },
    { value: 'ELDER_CARE', label: '老人陪护' },
    { value: 'PET_CARE', label: '宠物照料' },
    { value: 'MOVE_HELPER', label: '搬家协助' },
  ];

  const areaOptions = [
    { value: 'HAIDIAN', label: '海淀区' },
    { value: 'CHAOYANG', label: '朝阳区' },
    { value: 'FENGTAI', label: '丰台区' },
    { value: 'DONGCHENG', label: '东城区' },
    { value: 'XICHENG', label: '西城区' },
    { value: 'TONGZHOU', label: '通州区' },
    { value: 'SHUNYI', label: '顺义区' },
    { value: 'CHANGPING', label: '昌平区' },
    { value: 'DAXING', label: '大兴区' },
    { value: 'FANGSHAN', label: '房山区' },
  ];

  const fetchWorkers = async () => {
    setLoading(true);
    try {
      const result = await serviceWorkerApi.getAll();
      setWorkers(result.data || []);
    } catch (error) {
      message.error('获取服务人员列表失败：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchWorkers();
  }, []);

  const handleAdd = () => {
    setEditingWorker(null);
    form.resetFields();
    form.setFieldsValue({
      active: true,
      rating: 4.5,
      totalOrders: 0,
      complaintCount: 0,
      currentTaskCount: 0,
    });
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingWorker(record);
    form.setFieldsValue({
      name: record.name,
      phone: record.phone,
      skills: record.skills,
      serviceAreas: record.serviceAreas,
      active: record.active,
    });
    setModalVisible(true);
  };

  const handleViewDetail = (record) => {
    setSelectedWorker(record);
    setDetailModalVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      await serviceWorkerApi.delete(id);
      message.success('删除成功');
      fetchWorkers();
    } catch (error) {
      message.error('删除失败：' + error.message);
    }
  };

  const handleSubmit = async (values) => {
    try {
      const data = {
        ...values,
        availableTimes: {
          MONDAY: [
            { startTime: '08:00', endTime: '12:00' },
            { startTime: '14:00', endTime: '18:00' },
            { startTime: '19:00', endTime: '22:00' },
          ],
          TUESDAY: [
            { startTime: '08:00', endTime: '12:00' },
            { startTime: '14:00', endTime: '18:00' },
            { startTime: '19:00', endTime: '22:00' },
          ],
          WEDNESDAY: [
            { startTime: '08:00', endTime: '12:00' },
            { startTime: '14:00', endTime: '18:00' },
            { startTime: '19:00', endTime: '22:00' },
          ],
          THURSDAY: [
            { startTime: '08:00', endTime: '12:00' },
            { startTime: '14:00', endTime: '18:00' },
            { startTime: '19:00', endTime: '22:00' },
          ],
          FRIDAY: [
            { startTime: '08:00', endTime: '12:00' },
            { startTime: '14:00', endTime: '18:00' },
            { startTime: '19:00', endTime: '22:00' },
          ],
          SATURDAY: [
            { startTime: '08:00', endTime: '12:00' },
            { startTime: '14:00', endTime: '18:00' },
            { startTime: '19:00', endTime: '22:00' },
          ],
          SUNDAY: [
            { startTime: '08:00', endTime: '12:00' },
            { startTime: '14:00', endTime: '18:00' },
            { startTime: '19:00', endTime: '22:00' },
          ],
        },
      };

      if (editingWorker) {
        await serviceWorkerApi.update(editingWorker.id, data);
        message.success('更新成功');
      } else {
        await serviceWorkerApi.create(data);
        message.success('创建成功');
      }
      setModalVisible(false);
      fetchWorkers();
    } catch (error) {
      message.error('操作失败：' + error.message);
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
      title: '姓名',
      dataIndex: 'name',
      key: 'name',
      width: 100,
    },
    {
      title: '电话',
      dataIndex: 'phone',
      key: 'phone',
      width: 130,
    },
    {
      title: '技能',
      dataIndex: 'skills',
      key: 'skills',
      width: 250,
      render: (skills) => (
        <Space wrap size={[0, 4]}>
          {skills?.map((skill) => {
            const opt = skillOptions.find((o) => o.value === skill);
            return (
              <Tag key={skill} color="blue" style={{ marginBottom: 4 }}>
                {opt?.label || skill}
              </Tag>
            );
          })}
        </Space>
      ),
    },
    {
      title: '服务区域',
      dataIndex: 'serviceAreas',
      key: 'serviceAreas',
      width: 200,
      render: (areas) => (
        <Space wrap size={[0, 4]}>
          {areas?.map((area) => {
            const opt = areaOptions.find((o) => o.value === area);
            return (
              <Tag key={area} color="green" style={{ marginBottom: 4 }}>
                {opt?.label || area}
              </Tag>
            );
          })}
        </Space>
      ),
    },
    {
      title: '评分',
      dataIndex: 'rating',
      key: 'rating',
      width: 120,
      render: (rating) => (
        <Space>
          <Rate disabled defaultValue={rating} />
          <span>{rating}</span>
        </Space>
      ),
    },
    {
      title: '当前任务',
      dataIndex: 'currentTaskCount',
      key: 'currentTaskCount',
      width: 80,
      render: (count) => (
        <Tag color={count > 0 ? 'orange' : 'green'}>
          {count}个
        </Tag>
      ),
    },
    {
      title: '投诉数',
      dataIndex: 'complaintCount',
      key: 'complaintCount',
      width: 70,
      render: (count) => (
        <Tag color={count > 0 ? 'red' : 'default'}>
          {count}
        </Tag>
      ),
    },
    {
      title: '状态',
      dataIndex: 'active',
      key: 'active',
      width: 70,
      render: (active) => (
        <Tag color={active ? 'green' : 'gray'}>
          {active ? '在职' : '离职'}
        </Tag>
      ),
    },
    {
      title: '操作',
      key: 'action',
      width: 180,
      render: (_, record) => (
        <Space>
          <Button type="link" icon={<EyeOutlined />} onClick={() => handleViewDetail(record)}>
            详情
          </Button>
          <Button type="link" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" danger icon={<DeleteOutlined />} onClick={() => handleDelete(record.id)}>
            删除
          </Button>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <Card
        title="服务人员管理"
        extra={
          <Space>
            <Button icon={<ReloadOutlined />} onClick={fetchWorkers} loading={loading}>
              刷新
            </Button>
            <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
              新增人员
            </Button>
          </Space>
        }
      >
        <Table
          columns={columns}
          dataSource={workers}
          rowKey="id"
          loading={loading}
          pagination={{
            pageSize: 10,
            showTotal: (total) => `共 ${total} 条记录`,
          }}
          scroll={{ x: 1400 }}
        />
      </Card>

      <Modal
        title={editingWorker ? '编辑服务人员' : '新增服务人员'}
        open={modalVisible}
        onOk={() => form.submit()}
        onCancel={() => setModalVisible(false)}
        width={600}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
          initialValues={{
            active: true,
            rating: 4.5,
            totalOrders: 0,
            complaintCount: 0,
            currentTaskCount: 0,
          }}
        >
          <Form.Item
            name="name"
            label="姓名"
            rules={[{ required: true, message: '请输入姓名' }]}
          >
            <Input placeholder="请输入姓名" />
          </Form.Item>
          <Form.Item
            name="phone"
            label="电话"
            rules={[{ required: true, message: '请输入电话' }]}
          >
            <Input placeholder="请输入电话" />
          </Form.Item>
          <Form.Item
            name="skills"
            label="技能标签"
            rules={[{ required: true, message: '请选择技能' }]}
          >
            <Select
              mode="multiple"
              placeholder="请选择技能标签"
              options={skillOptions}
            />
          </Form.Item>
          <Form.Item
            name="serviceAreas"
            label="服务区域"
            rules={[{ required: true, message: '请选择服务区域' }]}
          >
            <Select
              mode="multiple"
              placeholder="请选择服务区域"
              options={areaOptions}
            />
          </Form.Item>
          <Form.Item name="active" label="是否在职" valuePropName="checked">
            <Switch checkedChildren="在职" unCheckedChildren="离职" />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="服务人员详情"
        open={detailModalVisible}
        onOk={() => setDetailModalVisible(false)}
        onCancel={() => setDetailModalVisible(false)}
        width={600}
        footer={null}
      >
        {selectedWorker && (
          <Descriptions bordered column={2}>
            <Descriptions.Item label="姓名" span={2}>
              {selectedWorker.name}
            </Descriptions.Item>
            <Descriptions.Item label="电话">
              {selectedWorker.phone}
            </Descriptions.Item>
            <Descriptions.Item label="状态">
              <Tag color={selectedWorker.active ? 'green' : 'gray'}>
                {selectedWorker.active ? '在职' : '离职'}
              </Tag>
            </Descriptions.Item>
            <Descriptions.Item label="综合评分">
              <Space>
                <Rate disabled defaultValue={selectedWorker.rating} />
                <span style={{ fontWeight: 'bold', color: '#1890ff' }}>
                  {selectedWorker.rating}分
                </span>
              </Space>
            </Descriptions.Item>
            <Descriptions.Item label="当前任务数">
              {selectedWorker.currentTaskCount}个
            </Descriptions.Item>
            <Descriptions.Item label="历史订单数">
              {selectedWorker.totalOrders}单
            </Descriptions.Item>
            <Descriptions.Item label="被投诉次数">
              <Tag color={selectedWorker.complaintCount > 0 ? 'red' : 'default'}>
                {selectedWorker.complaintCount}次
              </Tag>
            </Descriptions.Item>
            <Descriptions.Item label="技能标签" span={2}>
              <Space wrap size={[0, 4]}>
                {selectedWorker.skills?.map((skill) => {
                  const opt = skillOptions.find((o) => o.value === skill);
                  return (
                    <Tag key={skill} color="blue" style={{ marginBottom: 4 }}>
                      {opt?.label || skill}
                    </Tag>
                  );
                })}
              </Space>
            </Descriptions.Item>
            <Descriptions.Item label="服务区域" span={2}>
              <Space wrap size={[0, 4]}>
                {selectedWorker.serviceAreas?.map((area) => {
                  const opt = areaOptions.find((o) => o.value === area);
                  return (
                    <Tag key={area} color="green" style={{ marginBottom: 4 }}>
                      {opt?.label || area}
                    </Tag>
                  );
                })}
              </Space>
            </Descriptions.Item>
          </Descriptions>
        )}
      </Modal>
    </div>
  );
};

export default ServiceWorkers;
