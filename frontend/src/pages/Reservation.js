import React, { useEffect, useState } from 'react';
import {
  Card,
  Form,
  Select,
  DatePicker,
  Input,
  Button,
  Row,
  Col,
  List,
  Tag,
  message,
  Modal
} from 'antd';
import { CalendarOutlined, HomeOutlined, UserOutlined, PhoneOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { serviceItemApi, orderApi } from '../utils/api';

const { TextArea } = Input;

const Reservation = () => {
  const [form] = Form.useForm();
  const [serviceItems, setServiceItems] = useState([]);
  const [selectedItem, setSelectedItem] = useState(null);
  const [loading, setLoading] = useState(false);
  const [modalVisible, setModalVisible] = useState(false);
  const [createdOrder, setCreatedOrder] = useState(null);

  const serviceAreas = [
    { value: '海淀区', label: '海淀区' },
    { value: '朝阳区', label: '朝阳区' },
    { value: '丰台区', label: '丰台区' },
    { value: '东城区', label: '东城区' },
    { value: '西城区', label: '西城区' },
    { value: '通州区', label: '通州区' },
    { value: '顺义区', label: '顺义区' },
    { value: '昌平区', label: '昌平区' },
    { value: '大兴区', label: '大兴区' },
    { value: '房山区', label: '房山区' },
  ];

  const skillLabelMap = {
    HOUSE_CLEANING: '家庭保洁',
    DEEP_CLEANING: '深度保洁',
    WINDOW_CLEANING: '擦玻璃',
    KITCHEN_CLEANING: '厨房清洁',
    BATHROOM_CLEANING: '卫生间清洁',
    LAUNDRY: '洗衣服务',
    COOKING: '做饭服务',
    CHILD_CARE: '育儿服务',
    ELDER_CARE: '老人陪护',
    PET_CARE: '宠物照料',
    MOVE_HELPER: '搬家协助',
    REPAIR: '家电维修',
    PLUMBING: '管道疏通',
    ELECTRICAL: '电路维修',
  };

  const fetchServiceItems = async () => {
    try {
      const result = await serviceItemApi.getAll();
      setServiceItems(result.data || []);
    } catch (error) {
      message.error('获取服务项目失败：' + error.message);
    }
  };

  useEffect(() => {
    fetchServiceItems();
  }, []);

  const handleServiceItemSelect = (item) => {
    setSelectedItem(item);
    form.setFieldValue('serviceItemId', item.id);
  };

  const handleSubmit = async (values) => {
    if (!selectedItem) {
      message.warning('请先选择服务项目');
      return;
    }

    setLoading(true);
    try {
      const request = {
        serviceItemId: selectedItem.id,
        serviceTime: values.serviceTime.format('YYYY-MM-DD HH:mm:ss'),
        address: values.address,
        area: values.area,
        userName: values.userName,
        userPhone: values.userPhone,
        remark: values.remark,
      };

      const result = await orderApi.reserve(request);
      setCreatedOrder(result.data);
      setModalVisible(true);
      form.resetFields();
      setSelectedItem(null);
      message.success('预约成功！');
    } catch (error) {
      message.error('预约失败：' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const disabledDateTime = () => {
    return {
      disabledHours: () => {
        const hours = [];
        for (let i = 0; i < 24; i++) {
          if (i < 8 || i > 22) {
            hours.push(i);
          }
        }
        return hours;
      },
    };
  };

  const disabledDate = (current) => {
    return current && current < dayjs().startOf('day');
  };

  const getDefaultTime = () => {
    const tomorrow = dayjs().add(1, 'day');
    return tomorrow.hour(9).minute(0).second(0);
  };

  return (
    <div>
      <Card title="选择服务项目" style={{ marginBottom: 16 }}>
        <List
          grid={{ gutter: 16, xs: 1, sm: 2, md: 3, lg: 4 }}
          dataSource={serviceItems}
          renderItem={(item) => (
            <List.Item>
              <Card
                hoverable
                className="service-item-card"
                bordered={selectedItem?.id === item.id}
                style={{
                  borderColor: selectedItem?.id === item.id ? '#1890ff' : '#e8e8e8',
                }}
                onClick={() => handleServiceItemSelect(item)}
              >
                <Card.Meta
                  title={<span style={{ fontSize: 16, fontWeight: 'bold' }}>{item.name}</span>}
                  description={
                    <div>
                      <p style={{ color: '#666', marginBottom: 8 }}>{item.description}</p>
                      <div style={{ marginBottom: 8 }}>
                        {item.requiredSkills?.map((skill) => (
                          <Tag key={skill} color="blue" style={{ marginBottom: 4 }}>
                            {skillLabelMap[skill] || skill}
                          </Tag>
                        ))}
                      </div>
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                        <span style={{ color: '#ff4d4f', fontSize: 18, fontWeight: 'bold' }}>
                          ¥{item.basePrice}
                        </span>
                        <span style={{ color: '#999' }}>
                          约{item.durationMinutes}分钟
                        </span>
                      </div>
                    </div>
                  }
                />
              </Card>
            </List.Item>
          )}
        />
      </Card>

      <Card title="预约信息">
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
          initialValues={{
            userName: '默认用户',
            userPhone: '13800000000',
            serviceTime: getDefaultTime(),
          }}
        >
          <Row gutter={16}>
            <Col xs={24} sm={12}>
              <Form.Item
                name="serviceItemId"
                label="已选服务项目"
              >
                <Input
                  value={selectedItem?.name || ''}
                  placeholder="请点击上方服务卡片选择"
                  disabled
                  prefix={<HomeOutlined />}
                />
              </Form.Item>
            </Col>
            <Col xs={24} sm={12}>
              <Form.Item
                name="serviceTime"
                label="服务时间"
                rules={[{ required: true, message: '请选择服务时间' }]}
              >
                <DatePicker
                  showTime
                  style={{ width: '100%' }}
                  disabledDate={disabledDate}
                  disabledTime={disabledDateTime}
                  format="YYYY-MM-DD HH:mm"
                  placeholder="请选择服务时间"
                  prefix={<CalendarOutlined />}
                />
              </Form.Item>
            </Col>
            <Col xs={24} sm={12}>
              <Form.Item
                name="area"
                label="服务区域"
                rules={[{ required: true, message: '请选择服务区域' }]}
              >
                <Select placeholder="请选择服务区域" allowClear>
                  {serviceAreas.map((area) => (
                    <Select.Option key={area.value} value={area.value}>
                      {area.label}
                    </Select.Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
            <Col xs={24} sm={12}>
              <Form.Item
                name="address"
                label="详细地址"
                rules={[{ required: true, message: '请输入详细地址' }]}
              >
                <Input placeholder="请输入详细地址" />
              </Form.Item>
            </Col>
            <Col xs={24} sm={12}>
              <Form.Item
                name="userName"
                label="联系人姓名"
                rules={[{ required: true, message: '请输入联系人姓名' }]}
              >
                <Input placeholder="请输入联系人姓名" prefix={<UserOutlined />} />
              </Form.Item>
            </Col>
            <Col xs={24} sm={12}>
              <Form.Item
                name="userPhone"
                label="联系电话"
                rules={[{ required: true, message: '请输入联系电话' }]}
              >
                <Input placeholder="请输入联系电话" prefix={<PhoneOutlined />} />
              </Form.Item>
            </Col>
            <Col span={24}>
              <Form.Item name="remark" label="备注">
                <TextArea rows={3} placeholder="请输入备注信息（选填）" />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading} size="large">
              提交预约
            </Button>
          </Form.Item>
        </Form>
      </Card>

      <Modal
        title="预约成功"
        open={modalVisible}
        onOk={() => setModalVisible(false)}
        onCancel={() => setModalVisible(false)}
        footer={[
          <Button key="ok" type="primary" onClick={() => setModalVisible(false)}>
            确定
          </Button>,
        ]}
      >
        {createdOrder && (
          <div>
            <p><strong>订单号：</strong>{createdOrder.orderNo}</p>
            <p><strong>服务项目：</strong>{createdOrder.serviceItemName}</p>
            <p><strong>服务时间：</strong>{createdOrder.serviceTime}</p>
            <p><strong>服务人员：</strong>{createdOrder.serviceWorkerName || '系统正在分配...'}</p>
            <p><strong>基础金额：</strong>¥{createdOrder.basePrice}</p>
            <p style={{ color: '#1890ff' }}>
              系统已根据技能、区域、时间、评分、任务数自动分配服务人员！
            </p>
          </div>
        )}
      </Modal>
    </div>
  );
};

export default Reservation;
