import { test, expect } from '@playwright/test';

const STUDENT_ID = '202310307';

test.describe('Orders API', () => {

  test('valid request returns 201 with id, status, and total', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: {
        customerId: `C-${STUDENT_ID}`,
        quantity: 2,
        unitPrice: 30
      }
    });

    expect(response.status()).toBe(201);

    const body = await response.json();
    expect(body.id).toBeTruthy();
    expect(body.status).toBe('PAID');
    expect(body.total).toBe(60);
  });

  test('returned total matches quantity and price', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: {
        customerId: `C-${STUDENT_ID}`,
        quantity: 3,
        unitPrice: 25
      }
    });

    expect(response.status()).toBe(201);

    const body = await response.json();
    expect(body.total).toBe(75);
  });

  test('empty customer id returns 400', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: {
        customerId: '',
        quantity: 1,
        unitPrice: 10
      }
    });

    expect(response.status()).toBe(400);
  });

  test('quantity of zero returns 400', async ({ request }) => {
    const response = await request.post('/api/orders', {
      data: {
        customerId: `C-${STUDENT_ID}`,
        quantity: 0,
        unitPrice: 10
      }
    });

    expect(response.status()).toBe(400);
  });

  test('reading an unknown order id returns 404', async ({ request }) => {
    const response = await request.get('/api/orders/does-not-exist');

    expect(response.status()).toBe(404);
  });

  test('created order can be read back', async ({ request }) => {
    const createResponse = await request.post('/api/orders', {
      data: {
        customerId: `C-${STUDENT_ID}`,
        quantity: 2,
        unitPrice: 30
      }
    });

    expect(createResponse.status()).toBe(201);
    const created = await createResponse.json();

    const getResponse = await request.get(`/api/orders/${created.id}`);
    expect(getResponse.status()).toBe(200);

    const fetched = await getResponse.json();
    expect(fetched.id).toBe(created.id);
    expect(fetched.total).toBe(60);
  });

});