function formatCurrency(value) {
  return `Rs.${value.toFixed(2)}`;
}

async function loadPaymentHistory() {
  try {
    const response = await fetch('PaymentHistory'); // or your exact servlet path
    if (!response.ok) throw new Error('Failed to load payment history');

    const json = await response.json();

    const container = document.getElementById('paymentHistoryContainer');
    if (!container) {
      console.error("Element with id 'paymentHistoryContainer' not found");
      return;
    }

    if (!json.status || !json.paymentHistory || json.paymentHistory.length === 0) {
      container.innerHTML =
        `<p class="text-center py-10 text-gray-600">No payment history available.</p>`;
      return;
    }

    const orders = json.paymentHistory;

    container.innerHTML = '';

    orders.forEach(order => {
      let orderTotal = 0;

      const itemsRows = order.items.map(item => {
        const subtotal = item.price * item.quantity;
        orderTotal += subtotal;

        return `
          <tr class="border-b border-gray-200">
            <td class="px-3 py-2">${item.productName}</td>
            <td class="px-3 py-2">${formatCurrency(item.price)}</td>
            <td class="px-3 py-2">${item.quantity}</td>
            <td class="px-3 py-2">${formatCurrency(subtotal)}</td>
          </tr>
        `;
      }).join('');

      const orderHtml = `
        <div class="border rounded-lg shadow-sm p-4 bg-white mb-8">
          <div class="flex justify-between mb-4">
            <div>
              <p class="font-semibold text-lg">Order ID: <span class="text-orange-600">#${order.orderId}</span></p>
              <p class="text-gray-600">Order Date: ${new Date(order.orderDate).toLocaleDateString()}</p>
            </div>
            <div class="font-semibold text-lg text-gray-800">
              Total: ${formatCurrency(orderTotal)}
            </div>
          </div>

          <table class="w-full text-left text-sm text-gray-700 border-t border-gray-300">
            <thead>
              <tr class="bg-orange-100">
                <th class="px-3 py-2">Product</th>
                <th class="px-3 py-2">Price</th>
                <th class="px-3 py-2">Quantity</th>
                <th class="px-3 py-2">Subtotal</th>
              </tr>
            </thead>
            <tbody>
              ${itemsRows}
            </tbody>
          </table>
        </div>
      `;

      container.insertAdjacentHTML('beforeend', orderHtml);
    });
  } catch (error) {
    console.error('Error loading payment history:', error);

    const container = document.getElementById('paymentHistoryContainer');
    if (container) {
      container.innerHTML =
        `<p class="text-center py-10 text-red-600">Failed to load payment history.</p>`;
    }
  }
}

window.addEventListener('load', loadPaymentHistory);
