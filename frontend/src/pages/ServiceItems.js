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
  Select,
  Switch,
  message,
  Space
} from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined } from '@ant-design/icons';
import { serviceItemApi } from '../utils/api';

const { TextArea } = Input;

const ServiceItems = () => {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [editingItem, setEditingItem] = useState(null);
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
    { value: 'REPAIR', label: '家电维修' },
    { value: 'PLUMBING', label: '管道疏通' },
    { value: 'ELECTRICAL', label: '电路维修' },
  ];

  const fetchItems = async () => {
    setLoading(true);
    try {
      const result = await serviceItemApi.getAll();
      setItems(result.data || []);
    } catch (error) {
      message.error('获取服务项目列表失败：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchItems();
  }, []);

  const handleAdd = () => {
    setEditingItem(null);
    form.resetFields();
    form.setFieldsValue({
      enabled: true,
      durationMinutes: 120,
    });
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setEditingItem(record);
    form.setFieldsValue({
      name: record.name,
      description: record.description,
      basePrice: record.basePrice,
      durationMinutes: record.durationMinutes,
      requiredSkills: record.requiredSkills,
      enabled: record.enabled,
    });
    setModalVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      await serviceItemApi.delete(id);
      message.success('删除成功');
      fetchItems();
    } catch (error) {
      message.error('删除失败：' + error.message);
    }
  };

  const handleSubmit = async (values) => {
    try {
      if (editingItem) {
        await serviceItemApi.update(editingItem.id, values);
        message.success('更新成功');
      } else {
        await serviceItemApi.create(values);
        message.success('创建成功');
      }
      setModalVisible(false);
      fetchItems();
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
      title: '服务名称',
      dataIndex: 'name',
      key: 'name',
      width: 150,
    },
    {
      title: '描述',
      dataIndex: 'description',
      key: 'description',
      ellipsis: true,
    },
    {
      title: '基础价格',
      dataIndex: 'basePrice',
      key: 'basePrice',
      width: 100,
      render: (price) => <span style={{ color: '#ff4d4f', fontWeight: 'bold' }}>¥{price}</span>,
    },
    {
      title: '服务时长',
      dataIndex: 'durationMinutes',
      key: 'durationMinutes',
      width: 100,
      render: (minutes) => `${minutes}分钟`,
    },
    {
      title: '所需技能',
      dataIndex: 'requiredSkills',
      key: 'requiredSkills',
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
      title: '状态',
      dataIndex: 'enabled',
      key: 'enabled',
      width: 80,
      render: (enabled) => (
        <Tag color={enabled ? 'green' : 'gray'}>{enabled ? '启用' : '禁用'}</Tag>
      ),
    },
    {
      title: '操作',
      key: 'action',
      width: 150,
      render: (_, record) => (
        <Space>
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
        title="服务项目管理"
        extra={
          <Space>
            <Button icon={<ReloadOutlined />} onClick={fetchItems} loading={loading}>
              刷新
            </Button>
            <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>
              新增服务
            </Button>
          </Space>
        }
      >
        <Table
          columns={columns}
          dataSource={items}
          rowKey="id"
          loading={loading}
          pagination={{
            pageSize: 10,
            showTotal: (total) => `共 ${total} 条记录`,
          }}
          scroll={{ x: 1000 }}
        />
      </Card>

      <Modal
        title={editingItem ? '编辑服务项目' : '新增服务项目'}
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
            enabled: true,
            durationMinutes: 120,
          }}
        >
          <Form.Item
            name="name"
            label="服务名称"
            rules={[{ required: true, message: '请输入服务名称' }]}
          >
            <Input placeholder="请输入服务名称" />
          </Form.Item>
          <Form.Item
            name="description"
            label="服务描述"
            rules={[{ required: true, message: '请输入服务描述' }]}
          >
            <TextArea rows={3} placeholder="请输入服务描述" />
          </Form.Item>
          <Form.Item
            name="basePrice"
            label="基础价格（元）"
            rules={[{ required: true, message: '请输入基础价格' }]}
          >
            <InputNumber
              style={{ width: '100%' }}
              min={0}
              precision={2}
              placeholder="请输入基础价格"
            />
          </Form.Item>
          <Form.Item
            name="durationMinutes"
            label="服务时长（分钟）"
            rules={[{ required: true, message: '请输入服务时长' }]}
          >
            <InputNumber
              style={{ width: '100%' }}
              min={1}
              placeholder="请输入服务时长"
            />
          </Form.Item>
          <Form.Item
            name="requiredSkills"
            label="所需技能"
            rules={[{ required: true, message: '请选择所需技能' }]}
          >
            <Select
              mode="multiple"
              placeholder="请选择所需技能"
              options={skillOptions}
            />
          </Form.Item>
          <Form.Item name="enabled" label="是否启用" valuePropName="checked">
            <Switch checkedChildren="启用" unCheckedChildren="禁用" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default ServiceItems;
