let isTableVisible = false; // Track table visibility state
let employees = [];
let visible = false; // Track the visibility of the form card

// Function to fetch products and toggle visibility
function saveEmployee() {
  window.location.href = "../pages/createEmployee.html";
}
function saveMarket() {
  window.location.href = "../pages/save-market.html";
}
async function showMainStorage() {
  const searchContainer = document.querySelector(".search-container");
  const tableContainer = document.getElementById("storage-table");

  if (isTableVisible) {
    // Hide search bar and table
    searchContainer.style.display = "none";
    tableContainer.innerHTML = ""; // Clear the table
    isTableVisible = false;
    document.getElementById("main-storage").innerText = "Main Storage";
  } else {
    // Show search bar and fetch products
    searchContainer.style.display = "flex";

    try {
      const response = await fetch(
        "http://localhost:8080/main-storage/get-all-products"
      );
      if (!response.ok) {
        throw new Error("Failed to fetch products");
      }

      const products = await response.json();
      generateTable(products);
      isTableVisible = true;
      document.getElementById("main-storage").innerText = "Hide Table";
    } catch (error) {
      console.error("Error:", error);
      alert("An error occurred while fetching the products.");
    }
  }
}

// Function to generate the table dynamically
// Function to dynamically generate table with Edit and Change Price buttons
function generateTable(products) {
  const tableContainer = document.getElementById("storage-table");
  tableContainer.innerHTML = ""; // Clear old table if any

  const table = document.createElement("table");
  table.setAttribute("id", "product-table");

  const thead = document.createElement("thead");
  const headerRow = document.createElement("tr");
  const headers = [
    "Product ID",
    "Category",
    "Brand",
    "Name",
    "Quantity",
    "Price",
    "Actions",
  ];

  headers.forEach((headerText) => {
    const th = document.createElement("th");
    th.textContent = headerText;
    headerRow.appendChild(th);
  });

  thead.appendChild(headerRow);
  table.appendChild(thead);

  const tbody = document.createElement("tbody");

  products.forEach((product) => {
    const row = document.createElement("tr");

    const productIdCell = document.createElement("td");
    const categoryCell = document.createElement("td");
    const brandCell = document.createElement("td");
    const nameCell = document.createElement("td");
    const quantityCell = document.createElement("td");
    const priceCell = document.createElement("td");

    productIdCell.textContent = product.product_id;
    categoryCell.textContent = product.category;
    brandCell.textContent = product.brand || "N/A";
    nameCell.textContent = product.name;
    quantityCell.textContent = product.quantity;
    priceCell.textContent = `$${product.price.toFixed(2)}`;

    const actionsCell = document.createElement("td");

    const deleteButton = document.createElement("button");
    deleteButton.textContent = "Delete";
    deleteButton.onclick = () => handleDelete(product.product_id);

    const restockButton = document.createElement("button");
    restockButton.textContent = "Restock";
    restockButton.onclick = () => showRestockField(product.product_id, row);

    const editButton = document.createElement("button");
    editButton.textContent = "Edit";
    editButton.onclick = () => enableEditMode(product, row);

    const changePriceButton = document.createElement("button");
    changePriceButton.textContent = "Change Price";
    changePriceButton.onclick = () =>
      showPriceEditField(product.product_id, priceCell);

    actionsCell.appendChild(editButton);
    actionsCell.appendChild(deleteButton);
    actionsCell.appendChild(restockButton);
    actionsCell.appendChild(changePriceButton);

    row.appendChild(productIdCell);
    row.appendChild(categoryCell);
    row.appendChild(brandCell);
    row.appendChild(nameCell);
    row.appendChild(quantityCell);
    row.appendChild(priceCell);
    row.appendChild(actionsCell);

    tbody.appendChild(row);
  });

  table.appendChild(tbody);
  tableContainer.appendChild(table);
}

// Edit Mode - Allow editing category, brand, and name
function enableEditMode(product, row) {
  const cells = row.querySelectorAll("td");
  const categoryCell = cells[1];
  const brandCell = cells[2];
  const nameCell = cells[3];

  const originalValues = {
    category: product.category,
    brand: product.brand,
    name: product.name,
  };

  // Replace cells with input fields
  categoryCell.innerHTML = `<input type="text" value="${originalValues.category}" />`;
  brandCell.innerHTML = `<input type="text" value="${originalValues.brand}" />`;
  nameCell.innerHTML = `<input type="text" value="${originalValues.name}" />`;

  const actionsCell = row.querySelector("td:last-child");
  actionsCell.innerHTML = "";

  const submitButton = document.createElement("button");
  submitButton.textContent = "Submit";
  submitButton.onclick = async () => {
    const updatedData = {
      category: categoryCell.querySelector("input").value,
      brand: brandCell.querySelector("input").value,
      name: nameCell.querySelector("input").value,
    };

    try {
      const response = await fetch(
        "http://localhost:8080/main-storage/update",
        {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            product_id: product.product_id,
            ...updatedData,
          }),
        }
      );

      if (!response.ok) {
        throw new Error("Failed to edit product");
      }

      alert("Product updated successfully");
      showMainStorage();
      showMainStorage();
    } catch (error) {
      console.error("Error:", error);
      alert("Failed to edit product");
    }
  };

  const cancelButton = document.createElement("button");
  cancelButton.textContent = "Cancel";
  cancelButton.onclick = () => {
    showMainStorage();
    showMainStorage();
  };

  actionsCell.appendChild(submitButton);
  actionsCell.appendChild(cancelButton);
}

// Change Price with a cancel button
function showPriceEditField(productId, priceCell) {
  const originalPrice = parseFloat(priceCell.textContent.replace("$", ""));

  priceCell.innerHTML = `
        <input type="number" step="0.01" value="${originalPrice}" />
        <button>Submit</button>
        <button>Cancel</button>
    `;

  const inputField = priceCell.querySelector("input");
  const submitButton = priceCell.querySelectorAll("button")[0];
  const cancelButton = priceCell.querySelectorAll("button")[1];

  submitButton.onclick = async () => {
    const newPrice = parseFloat(inputField.value);

    if (isNaN(newPrice) || newPrice <= 0) {
      alert("Please enter a valid price");
      return;
    }

    try {
      const response = await fetch(
        `http://localhost:8080/main-storage/update-price?productId=${productId}&newPrice=${newPrice}`,
        {
          method: "POST",
          headers: { "Content-Type": "application/json" },
        }
      );

      if (!response.ok) {
        throw new Error("Failed to change price");
      }

      alert("Price updated successfully");
      showMainStorage();
      showMainStorage();
    } catch (error) {
      console.error("Error:", error);
      alert("Error while updating price");
    }
  };

  cancelButton.onclick = () => {
    showMainStorage();
    showMainStorage();
  };
}

// Handle Delete action
async function handleDelete(productId) {
  try {
    const response = await fetch(
      `http://localhost:8080/main-storage/delete?productId=${productId}`,
      {
        method: "GET",
        headers: { "Content-Type": "application/json" },
      }
    );

    if (!response.ok) {
      throw new Error("Failed to delete product");
    }

    alert("Product deleted successfully");
    showMainStorage();
    showMainStorage(); // Re-render the table
  } catch (error) {
    console.error("Error:", error);
    alert("Error deleting product");
  }
}

// Show restock field dynamically
function showRestockField(productId, row) {
  const actionsCell = row.querySelector("td:last-child");
  actionsCell.innerHTML = ""; // Clear the current buttons

  const inputField = document.createElement("input");
  inputField.type = "number";
  inputField.min = "0";
  inputField.placeholder = "Enter quantity";

  const submitButton = document.createElement("button");
  submitButton.textContent = "Submit";
  submitButton.onclick = async () =>
    await handleRestock(productId, inputField.value);

  const cancelButton = document.createElement("button");
  cancelButton.textContent = "Cancel";
  cancelButton.onclick = () => {
    cancelRestockField(row);
    showMainStorage();
    showMainStorage();
  };

  actionsCell.appendChild(inputField);
  actionsCell.appendChild(submitButton);
  actionsCell.appendChild(cancelButton);
}

// Cancel the restock field and return buttons to their default state
function cancelRestockField(row) {
  const actionsCell = row.querySelector("td:last-child");
  actionsCell.innerHTML = "";

  const deleteButton = document.createElement("button");
  deleteButton.textContent = "Delete";
  deleteButton.onclick = () =>
    handleDelete(row.querySelector("td:first-child").textContent);

  const restockButton = document.createElement("button");
  restockButton.textContent = "Restock";
  restockButton.onclick = () =>
    showRestockField(row.querySelector("td:first-child").textContent, row);

  actionsCell.appendChild(deleteButton);
  actionsCell.appendChild(restockButton);
}

// Handle Restock action
async function handleRestock(productId, quantity) {
  if (!quantity || parseInt(quantity) <= 0) {
    alert("Please enter a valid quantity");
    return;
  }

  try {
    const response = await fetch(
      `http://localhost:8080/main-storage/restock?productId=${productId}&quantity=${quantity}`,
      {
        method: "GET",
        headers: { "Content-Type": "application/json" },
      }
    );

    if (!response.ok) {
      throw new Error("Restock failed");
    }

    alert("Restock successful");
    showMainStorage();
    showMainStorage(); // Re-render the table
  } catch (error) {
    console.error("Error:", error);
    alert("Error during restock");
  }
}

// Function to filter the table by name
function filterTable() {
  const searchValue = document.getElementById("search-bar").value.toLowerCase();
  const table = document.getElementById("product-table");
  const rows = table.querySelectorAll("tbody tr");

  rows.forEach((row) => {
    const nameCell = row.children[3]; // Assuming 'Name' is the 4th column
    const nameText = nameCell.textContent.toLowerCase();

    // Toggle row visibility based on search value
    row.style.display = nameText.includes(searchValue) ? "" : "none";
  });
}
let isOrdersTableVisible = false; // State to track visibility of the orders table

// Function to toggle the visibility of the Orders table
function function5() {
  if (isOrdersTableVisible) {
    hideOrdersTable();
  } else {
    fetchOrders();
  }
}

// Fetch the data from the backend API
async function fetchOrders() {
  document.getElementById("orders").innerText = "Hide Table";
  const tableContainer = document.getElementById("storage-table");
  tableContainer.innerHTML = ""; // Clear table content before rendering new data

  try {
    const response = await fetch("http://localhost:8080/orders/get-all");

    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`);
    }

    const data = await response.json();
    renderOrdersTable(data);
    isOrdersTableVisible = true; // Update the visibility state
  } catch (error) {
    console.error("Error fetching data:", error);
    tableContainer.innerHTML = `<p class="error">Failed to load orders. Please try again later.</p>`;
  }
}

// Function to dynamically render the fetched orders in a table
function renderOrdersTable(orders) {
  const tableContainer = document.getElementById("storage-table");

  if (orders.length === 0) {
    tableContainer.innerHTML = "<p>No orders found.</p>";
    return;
  }

  const tableHTML = `
        <table class="table table-striped">
            <thead>
                <tr>
                    <th>Order ID</th>
                    <th>Product ID</th>
                    <th>Quantity</th>
                    <th>Market ID</th>
                    <th>Status</th>
                    <th>Accepted Quantity</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                ${orders
                  .map(
                    (order) => `
                    <tr>
                        <td>${order.order_id}</td>
                        <td>${order.product_id}</td>
                        <td>${order.quantity}</td>
                        <td>${order.market.market_id}</td>
                        <td>${order.status}</td>
                        <td><input type="number" id="acceptedQuantity-${order.order_id}" placeholder="Enter Quantity" min="0" max="${order.quantity}" class="form-control" style="width: 100px;"></td>
                        <td>
                            <button class="btn btn-success" onclick="reviewOrder(1, ${order.order_id}, ${order.product_id}, '${order.status}', ${order.market.market_id})">Accept</button>
                            <button class="btn btn-danger" onclick="reviewOrder(0, ${order.order_id}, ${order.product_id}, '${order.status}', ${order.market.market_id})">Reject</button>
                        </td>
                    </tr>
                `
                  )
                  .join("")}
            </tbody>
        </table>
    `;

  tableContainer.innerHTML = tableHTML;
}

// Function to hide the orders table
function hideOrdersTable() {
  document.getElementById("orders").innerText = "Orders";
  const tableContainer = document.getElementById("storage-table");
  tableContainer.innerHTML = "";
  isOrdersTableVisible = false; // Reset visibility state
}

// Function to handle Accept/Reject logic and send appropriate data to the server
async function reviewOrder(agreement, orderId, productId, status, marketId) {
  let acceptedQuantity = 0; // Default to 0 if rejected
  if (agreement === 1) {
    // If it's accepted, get the entered quantity
    const acceptedQuantityInput = document.getElementById(
      `acceptedQuantity-${orderId}`
    );
    if (
      !acceptedQuantityInput ||
      isNaN(acceptedQuantityInput.value) ||
      parseInt(acceptedQuantityInput.value) < 0
    ) {
      alert("Please enter a valid quantity.");
      return;
    }
    acceptedQuantity = parseInt(acceptedQuantityInput.value);
  }

  try {
    const response = await fetch(
      `http://localhost:8080/admin/reviewOrder?agreement=${agreement}&order_id=${orderId}&product_id=${productId}&quantity=${acceptedQuantity}&status=${status}&acceptedQuantity=${acceptedQuantity}&market_id=${marketId}`
    );

    if (!response.ok) {
      throw new Error("Failed to process the review.");
    }
    fetchOrders();
    renderOrdersTable(orders);
    const result = await response.json();
    alert(agreement === 1 ? "Order Accepted!" : "Order Rejected!");
    console.log("Response: ", result);
  } catch (error) {
    console.error("Error: ", error);
  }
}

let tableVisible = false; // To track visibility

// Toggle visibility of the market employees input container
function toggleMarketEmployees() {
  const inputContainer = document.getElementById("input-container");
  if (inputContainer.style.display === "none") {
    inputContainer.style.display = "flex";
    document.getElementById("viewMarketEmployees").innerText =
      "Hide Searcher bar ";
  } else {
    inputContainer.style.display = "none";
    const container = document.getElementById("market-emp-searcher-table");
    container.innerHTML = ""; // Clear table if hiding
    tableVisible = false;
    document.getElementById("market-emp-searcher").innerText = "";
    document.getElementById("viewMarketEmployees").innerText =
      "View Market Employees ";
  }
}

async function loadTable() {
  const container = document.getElementById("market-emp-searcher-table");
  const marketNameInput = document.getElementById("marketName").value.trim();
  document.getElementById("viewMarketEmployees").innerText = "Hide Table";

  if (!marketNameInput) {
    alert("Please enter a market name");
    return;
  }

  try {
    const response = await fetch(
      `http://localhost:8080/market/market-employees?market_name=${marketNameInput}`
    );

    if (response.status === 200) {
      const data = await response.json();
      container.innerHTML = ""; // Clear previous data
      const table = createTable(data);
      container.appendChild(table);
      tableVisible = true;
      document.getElementById("market-emp-searcher").innerText = ""; // Clear error message
    } else {
      const errorData = await response.text();
      document.getElementById(
        "market-emp-searcher"
      ).innerText = `Error: ${errorData}`;
      container.innerHTML = ""; // Clear table if not successful
      tableVisible = false;
    }
  } catch (error) {
    console.error("Error fetching data:", error);
    document.getElementById("market-emp-searcher").innerText =
      "Unexpected server error.";
    container.innerHTML = "";
  }
}

function createTable(data) {
  const table = document.createElement("table");
  table.classList.add("table", "table-bordered");

  // Create Table Header
  const thead = document.createElement("thead");
  thead.innerHTML = `
        <tr>
          <th>ID</th>
          <th>Name</th>
          <th>Email</th>
          <th>Birthday</th>
          <th>Role</th>
        </tr>
    `;
  table.appendChild(thead);

  // Create Table Body
  const tbody = document.createElement("tbody");
  if (data.length === 0) {
    tbody.innerHTML = `<tr><td colspan="5">No data available</td></tr>`;
  } else {
    data.forEach((employee) => {
      const row = document.createElement("tr");
      row.innerHTML = `
                <td>${employee.employee_id}</td>
                <td>${employee.employee_name}</td>
                <td>${employee.email}</td>
                <td>${employee.birthday}</td>
                <td>${employee.role}</td>
            `;
      tbody.appendChild(row);
    });
  }

  table.appendChild(tbody);
  return table;
}
///////////////////////////////
document.addEventListener("DOMContentLoaded", () => {
  const apiUrl = "http://localhost:8080/employee/get-all-employees";

  const toggleButton = document.getElementById("toggleTableBtn");
  const tableContainer = document.getElementById("employee-table");

  let tableVisible = false;

  toggleButton.addEventListener("click", async () => {
    if (tableVisible) {
      tableContainer.innerHTML = "";
      tableVisible = false;
      toggleButton.textContent = "Show Employees";
    } else {
      try {
        const response = await fetch(apiUrl);
        if (!response.ok) {
          throw new Error(`HTTP error! Status: ${response.status}`);
        }
        const data = await response.json();
        renderTable(data);
        tableVisible = true;
        toggleButton.textContent = "Hide Table";
      } catch (error) {
        console.error("Error fetching data:", error);
        tableContainer.innerHTML =
          "<p>Failed to fetch data. Please try again later.</p>";
      }
    }
  });

  function renderTable(data) {
    const table = document.createElement("table");
    table.style.width = "100%";
    table.style.borderCollapse = "collapse";

    const headerRow = document.createElement("tr");
    ["Employee ID", "Employee Name", "Email", "Birthday", "Role"].forEach(
      (headerText) => {
        const th = document.createElement("th");
        th.textContent = headerText;
        headerRow.appendChild(th);
      }
    );
    table.appendChild(headerRow);

    data.forEach((employee) => {
      const row = document.createElement("tr");

      [
        employee.employee_id,
        employee.employee_name,
        employee.email,
        employee.birthday,
        employee.role,
      ].forEach((value) => {
        const td = document.createElement("td");
        td.textContent = value;
        td.style.border = "1px solid #000";
        td.style.padding = "8px";
        row.appendChild(td);
      });

      table.appendChild(row);
    });

    tableContainer.innerHTML = "";
    tableContainer.appendChild(table);
  }
});
document.addEventListener("DOMContentLoaded", () => {
  const apiUrl = "http://localhost:8080/sales/all-sales";
  const marketSalesApi = "http://localhost:8080/sales/market-sales";

  const tableContainer = document.getElementById("toggleSalesTable");
  const toggleButton = document.getElementById("salesTableButton");
  let salesVisible = false;

  if (!tableContainer || !toggleButton) {
    console.error("Error: Missing required DOM elements.");
    alert(
      "Could not find table container or toggle button. Please check your HTML."
    );
    return;
  }

  async function toggleSalesTable() {
    try {
      const response = await fetch(apiUrl);
      if (!response.ok) {
        throw new Error(`HTTP error! Status: ${response.status}`);
      }

      const data = await response.json();

      if (!salesVisible) {
        const table = document.createElement("table");
        table.style.borderCollapse = "collapse";
        table.style.width = "100%";
        table.style.margin = "10px 0";

        const thead = document.createElement("thead");
        const tbody = document.createElement("tbody");

        // Table headers
        const headers = ["Market ID", "Market Name", "Total Sales", "Actions"];
        const headerRow = document.createElement("tr");

        headers.forEach((headerText) => {
          const th = document.createElement("th");
          th.textContent = headerText;
          th.style.border = "1px solid #ddd";
          th.style.padding = "8px";
          th.style.backgroundColor = "#f2f2f2";
          th.style.textAlign = "left";
          headerRow.appendChild(th);
        });

        thead.appendChild(headerRow);

        // Table rows
        data.forEach((item) => {
          const row = document.createElement("tr");

          const marketIdCell = document.createElement("td");
          marketIdCell.textContent = item.market_id;
          marketIdCell.style.border = "1px solid #ddd";
          marketIdCell.style.padding = "8px";

          const marketNameCell = document.createElement("td");
          marketNameCell.textContent = item.market_name;
          marketNameCell.style.border = "1px solid #ddd";
          marketNameCell.style.padding = "8px";

          const marketSumTotalCell = document.createElement("td");
          marketSumTotalCell.textContent = item.market_sum_total;
          marketSumTotalCell.style.border = "1px solid #ddd";
          marketSumTotalCell.style.padding = "8px";

          const actionCell = document.createElement("td");
          actionCell.style.border = "1px solid #ddd";
          actionCell.style.padding = "8px";
          const actionButton = document.createElement("button");
          actionButton.textContent = "View Sales Details";
          actionButton.className = "view-sales-button";
          actionButton.style.cursor = "pointer";
          actionButton.onclick = () => toggleMarketSales(item.market_id, row);
          actionCell.appendChild(actionButton);

          row.appendChild(marketIdCell);
          row.appendChild(marketNameCell);
          row.appendChild(marketSumTotalCell);
          row.appendChild(actionCell);

          tbody.appendChild(row);
        });

        table.appendChild(thead);
        table.appendChild(tbody);

        tableContainer.appendChild(table);
        toggleButton.textContent = "Hide Table";
      } else {
        tableContainer.innerHTML = ""; // Clear the table
        toggleButton.textContent = "Markets Sales";
      }

      salesVisible = !salesVisible;
    } catch (error) {
      console.error("Error fetching or displaying table:", error);
      alert("Failed to fetch data from the API. Please check your connection.");
    }
  }

  async function toggleMarketSales(marketId, rowElement) {
    // Check if sales table already exists under this row
    let existingSalesTable = rowElement.nextElementSibling;
    if (
      existingSalesTable &&
      existingSalesTable.classList.contains("sales-details-row")
    ) {
      // Remove the table if it exists
      existingSalesTable.remove();
      return;
    }

    try {
      const response = await fetch(`${marketSalesApi}?market_id=${marketId}`);
      if (!response.ok) {
        throw new Error(`HTTP error! Status: ${response.status}`);
      }

      const salesData = await response.json();

      // Create a new row for the nested sales table
      const detailsRow = document.createElement("tr");
      detailsRow.classList.add("sales-details-row");
      const detailsCell = document.createElement("td");
      detailsCell.colSpan = 4; // Span across all columns
      detailsCell.style.padding = "10px";

      // Create the nested table
      const detailsTable = document.createElement("table");
      detailsTable.style.border = "1px solid #ccc";
      detailsTable.style.width = "100%";
      detailsTable.style.borderCollapse = "collapse";

      const detailsThead = document.createElement("thead");
      const detailsTbody = document.createElement("tbody");

      const detailsHeaders = [
        "Sale ID",
        "Product ID",
        "Category",
        "Name",
        "Brand",
        "Quantity",
        "Total",
      ];
      const detailsHeaderRow = document.createElement("tr");

      detailsHeaders.forEach((headerText) => {
        const th = document.createElement("th");
        th.textContent = headerText;
        th.style.border = "1px solid #ddd";
        th.style.padding = "8px";
        th.style.backgroundColor = "#f2f2f2";
        th.style.textAlign = "left";
        detailsHeaderRow.appendChild(th);
      });

      detailsThead.appendChild(detailsHeaderRow);

      salesData.forEach((sale) => {
        const detailsRow = document.createElement("tr");

        const saleIdCell = document.createElement("td");
        saleIdCell.textContent = sale.sale_id;
        saleIdCell.style.border = "1px solid #ddd";
        saleIdCell.style.padding = "8px";

        const productIdCell = document.createElement("td");
        productIdCell.textContent = sale.product_id;
        productIdCell.style.border = "1px solid #ddd";
        productIdCell.style.padding = "8px";

        const categoryCell = document.createElement("td");
        categoryCell.textContent = sale.category;
        categoryCell.style.border = "1px solid #ddd";
        categoryCell.style.padding = "8px";

        const nameCell = document.createElement("td");
        nameCell.textContent = sale.name;
        nameCell.style.border = "1px solid #ddd";
        nameCell.style.padding = "8px";

        const brandCell = document.createElement("td");
        brandCell.textContent = sale.brand;
        brandCell.style.border = "1px solid #ddd";
        brandCell.style.padding = "8px";

        const quantityCell = document.createElement("td");
        quantityCell.textContent = sale.quantity;
        quantityCell.style.border = "1px solid #ddd";
        quantityCell.style.padding = "8px";

        const totalCell = document.createElement("td");
        totalCell.textContent = sale.total;
        totalCell.style.border = "1px solid #ddd";
        totalCell.style.padding = "8px";

        detailsRow.appendChild(saleIdCell);
        detailsRow.appendChild(productIdCell);
        detailsRow.appendChild(categoryCell);
        detailsRow.appendChild(nameCell);
        detailsRow.appendChild(brandCell);
        detailsRow.appendChild(quantityCell);
        detailsRow.appendChild(totalCell);

        detailsTbody.appendChild(detailsRow);
      });

      detailsTable.appendChild(detailsThead);
      detailsTable.appendChild(detailsTbody);

      detailsCell.appendChild(detailsTable);
      detailsRow.appendChild(detailsCell);

      // Insert the nested table row after the current row
      rowElement.after(detailsRow);
    } catch (error) {
      console.error("Error fetching or displaying market sales:", error);
      alert("Failed to fetch market sales. Please check your connection.");
    }
  }

  // Attach toggleSalesTable to the button
  toggleButton.addEventListener("click", toggleSalesTable);
});
let isFormVisible = false;

// Function to toggle the dynamic form visibility
function toggleForm() {
  const formContainer = document.getElementById("add-Product");
  if (isFormVisible) {
    formContainer.innerHTML = ""; // Clear the form
    isFormVisible = false;
    document.getElementById("add-Product-button").innerText = "Add Product";
  } else {
    showForm();
    isFormVisible = true;
  }
}

// Function to dynamically create and show the form
function showForm() {
  const formContainer = document.getElementById("add-Product");
  formContainer.innerHTML = ""; // Clear previous content
  document.getElementById("add-Product-button").innerText = "Hide Form";
  // Create form elements wrapped in a styled card UI
  const formCard = document.createElement("div");
  formCard.className = "form-card";
  formCard.innerHTML = `
        <h3>Add New Product</h3>
        <input type="text" id="category" placeholder="Category" />
        <input type="text" id="brand" placeholder="Brand" />
        <input type="text" id="product-name" placeholder="Name" />
        <input type="number" id="quantity" placeholder="Quantity" min="0" />
        <input type="number" id="price" placeholder="Price" min="0" step="0.01" />
        <div class="form-buttons">
            <button onclick="handleSubmit()">Submit</button>
            <button onclick="toggleForm()">Cancel</button>
        </div>
    `;

  formContainer.appendChild(formCard);
}

// Handle form submission
async function handleSubmit() {
  const category = document.getElementById("category").value;
  const brand = document.getElementById("brand").value;
  const name = document.getElementById("product-name").value;
  const quantity = parseInt(document.getElementById("quantity").value);
  const price = parseFloat(document.getElementById("price").value);

  // Validate the form fields
  if (!category || !brand || !name || isNaN(quantity) || isNaN(price)) {
    alert("Please fill all fields with valid data");
    return;
  }

  const productData = {
    category,
    brand,
    name,
    quantity,
    price,
  };

  console.log(productData);

  try {
    const response = await fetch(
      "http://localhost:8080/main-storage/add-product",
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(productData),
      }
    );

    if (!response.ok) {
      throw new Error("Failed to add product");
    }

    alert("Product added successfully");
    toggleForm(); // Hide the form after submission
  } catch (error) {
    console.error("Error:", error);
    alert("Error occurred while adding the product");
  }
}
let marketVisible = false;
document.getElementById("get-markets").addEventListener("click", () => {
  if (marketVisible) {
    hideTables();
  } else {
    fetchMarketsAndManagers();
  }
});
async function getAllEmployees() {
  try {
    const response = await fetch(
      "http://localhost:8080/employee/get-all-employees",
      {
        method: "GET",
      }
    );
    if (response.ok) {
      return await response.json();
    } else {
      console.log(response.body);
      console.log("hree");
    }
  } catch (error) {
    console.error("Error:", error);
  }
}
async function getMarkets() {
  try {
    const response = await fetch("http://localhost:8080/market/all", {
      method: "GET",
    });

    if (!response.ok) {
      throw new Error("Failed to fetch data.");
    }
    console.log(response.json);
    return await response.json();
  } catch (error) {
    console.error("Error fetching markets:", error);
    alert("Failed to fetch market data. Please try again later.");
  }
}

function renderMarketsTable(data) {
  const tableMarkets = document.getElementById("table-markets");
  tableMarkets.innerHTML = ""; // Clear old content

  const table = document.createElement("table");
  table.innerHTML = `
        <thead>
            <tr>
                <th>Market ID</th>
                <th>Market Name</th>
                <th>City</th>
            </tr>
        </thead>
        <tbody>
            ${data
              .map(
                (market) => `
                <tr>
                    <td>${market.market_id}</td>
                    <td>${market.market_name}</td>
                    <td>${market.city}</td>
                </tr>
            `
              )
              .join("")}
        </tbody>
    `;
  marketContainer.appendChild(table);
}
function hideTables() {
  marketVisible = false;
  document.getElementById("table-markets").textContent = "Show market";
}

// Fetch employees and markets, then display dropdowns in a styled card
async function addEmpToMarket() {
  const container = document.getElementById("addEmpToMarket");
  if (visible) {
    container.innerHTML = ""; // Clear content to hide the card
    visible = false;
  } else {
    try {
      const employees = await getUnassignedEmployees();
      const markets = await getMarkets();

      container.innerHTML = ""; // Clear existing content

      // Create form card
      const formCard = document.createElement("div");
      formCard.className = "form-card flex-column";

      // Create employee dropdown
      const employeeDropdown = document.createElement("select");
      employeeDropdown.className = "form-control";
      employeeDropdown.id = "employeeDropdown";
      employeeDropdown.innerHTML = `<option value="">--Select an Employee--</option>`;

      // Create market dropdown
      const marketDropdown = document.createElement("select");
      marketDropdown.className = "form-control";
      marketDropdown.id = "marketDropdown";
      marketDropdown.innerHTML = `<option value="">--Select a Market--</option>`;

      // Populate dropdowns with data
      populateDropdown(employeeDropdown, employees, "employee_id", "email");
      populateDropdown(marketDropdown, markets, "market_id", "market_name");

      // Create submit button
      const submitBtn = document.createElement("button");
      submitBtn.textContent = "Submit";
      submitBtn.addEventListener("click", () =>
        submitSelection(employeeDropdown, marketDropdown)
      );

      // Append elements to the form card
      formCard.appendChild(createLabel("Employee"));
      formCard.appendChild(employeeDropdown);
      formCard.appendChild(createLabel("Market"));
      formCard.appendChild(marketDropdown);
      formCard.appendChild(submitBtn);

      // Append form card to the container
      container.appendChild(formCard);
      visible = true;
    } catch (error) {
      console.error("Error fetching data:", error);
      alert("Failed to load data. Please try again later.");
    }
  }
}

// Helper function to create a label
function createLabel(text) {
  const label = document.createElement("label");
  label.textContent = text;
  return label;
}

// Populate dropdown with data
function populateDropdown(dropdown, data, valueKey, displayKey) {
  data.forEach((item) => {
    const option = document.createElement("option");
    option.value = item[valueKey];
    option.textContent = item[displayKey];
    dropdown.appendChild(option);
  });
}

// Submit selected employee and market IDs
async function submitSelection(employeeDropdown, marketDropdown) {
  const employeeId = employeeDropdown.value;
  const marketId = marketDropdown.value;

  if (!employeeId || !marketId) {
    alert("Please select both an employee and a market.");
    return;
  }

  try {
    const response = await fetch("http://localhost:8080/admin/add-emp-market", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ employeeId, marketId }),
    });

    if (response.ok) {
      alert("Employee assigned to market successfully.");
    } else {
      console.error("Failed to assign employee to market:", response.status);
    }
  } catch (error) {
    console.error("Error submitting selection:", error);
  }
}

// Fetch employees from the API
async function getUnassignedEmployees() {
  try {
    const response = await fetch(
      "http://localhost:8080/employee/unassigned-employees",
      { method: "GET" }
    );
    if (response.ok) {
      return await response.json();
    } else {
      throw new Error("Failed to fetch employees.");
    }
  } catch (error) {
    console.error("Error fetching employees:", error);
    alert("Failed to fetch employees.");
  }
}

// Fetch markets from the API
async function getMarkets() {
  try {
    const response = await fetch("http://localhost:8080/market/all", {
      method: "GET",
    });
    if (response.ok) {
      return await response.json();
    } else {
      throw new Error("Failed to fetch markets.");
    }
  } catch (error) {
    console.error("Error fetching markets:", error);
    alert("Failed to fetch markets.");
  }
}

// Setup container on DOM load
document.addEventListener("DOMContentLoaded", () => {
  const container = document.createElement("div");
  container.id = "container";
  document.body.appendChild(container);
});
