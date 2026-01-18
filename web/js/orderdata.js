let allOrders = [];

window.addEventListener("load", async function () {
  try {
    // Load orders
    const response = await fetch("OrderData");
    if (response.ok) {
      const json = await response.json();
      allOrders = json.orderList || [];

      const tbody = document.getElementById("ordersTbody");
      tbody.innerHTML = "";

      allOrders.forEach(order => {
        const tr = document.createElement("tr");
        tr.innerHTML = `
          <td>${order.id ?? ""}</td>
          <td>${order.customerName ?? ""}</td>
          <td>${formatCurrency(order.total)}</td>
          <td>${order.createdAt ?? ""}</td>
          <td>
            <button class="bg-blue-500 text-white px-3 py-1 rounded hover:bg-blue-600"
                    onclick="viewOrderItems(${order.id})">
              View Details
            </button>
            <button class="bg-green-500 text-white px-3 py-1 rounded hover:bg-green-600"
                    onclick="printOrder(${order.id})">
              Print
            </button>
          </td>
        `;
        tbody.appendChild(tr);
      });
    } else {
      console.error("Failed to fetch orders. Status:", response.status);
    }
  } catch (err) {
    console.error("Error loading orders:", err);
  }
});

async function viewOrderItems(orderId) {
  try {
    const response = await fetch(`OrderItemData?orderId=${orderId}`);
    if (response.ok) {
      const json = await response.json();
      const orderItems = json.orderItemList || [];

      const tbody = document.getElementById("orderItemsTbody");
      tbody.innerHTML = "";

      let total = 0;
      orderItems.forEach((item, index) => {
        const subtotal = (item.price || 0) * (item.qty || 0);
        total += subtotal;

        const tr = document.createElement("tr");
        tr.innerHTML = `
          <td>${index + 1}</td>
          <td>${item.productName ?? ""}</td>
          <td>${formatCurrency(item.price)}</td>
          <td>${item.qty ?? 0}</td>
          <td>${formatCurrency(subtotal)}</td>
        `;
        tbody.appendChild(tr);
      });

      document.getElementById("orderItemsTotal").textContent = formatCurrency(total);

      // Show the modal
      const modal = document.getElementById("orderModal");
      modal.classList.remove("hidden");
    } else {
      console.error("Failed to fetch order items. Status:", response.status);
    }
  } catch (err) {
    console.error("Error loading order items:", err);
  }
}

function closeOrderItemsModal() {
  const modal = document.getElementById("orderModal");
  modal.classList.add("hidden");

  // Clear order items table on close
  const tbody = document.getElementById("orderItemsTbody");
  tbody.innerHTML = "";
  document.getElementById("orderItemsTotal").textContent = "0.00";
}

function printOrder(orderId) {
  const order = allOrders.find(o => o.id === orderId);
  if (!order) return;

  const printWindow = window.open("", "_blank");
  printWindow.document.write(`
    <html>
    <head>
      <title>Order #${order.id}</title>
      <style>
        body { font-family: Arial, sans-serif; padding: 20px; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { border: 1px solid #ddd; padding: 8px; }
        th { background-color: #f4f4f4; }
      </style>
    </head>
    <body>
      <h2>Order #${order.id}</h2>
      <p>Customer: ${order.customerName ?? ""}</p>
      <p>Total: ${formatCurrency(order.total)}</p>
    </body>
    </html>
  `);
  printWindow.document.close();
  printWindow.print();
}

function printOrderItems() {
  const modal = document.getElementById("orderModal");
  const printWindow = window.open("", "_blank");
  printWindow.document.write(`
    <html>
    <head>
      <title>Order Items</title>
      <style>
        body { font-family: Arial, sans-serif; padding: 20px; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { border: 1px solid #ddd; padding: 8px; }
        th { background-color: #f4f4f4; }
      </style>
    </head>
    <body>
      ${modal.innerHTML}
    </body>
    </html>
  `);
  printWindow.document.close();
  printWindow.print();
}

// Helper function to format currency safely
function formatCurrency(value) {
  return (typeof value === "number" && !isNaN(value))
    ? value.toFixed(2)
    : "0.00";
}

// Event listeners for modal buttons
document.getElementById("closeOrderModal").addEventListener("click", closeOrderItemsModal);
document.getElementById("printOrderItemsBtn").addEventListener("click", printOrderItems);
