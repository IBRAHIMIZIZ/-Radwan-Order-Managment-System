let productsList = [];
let fullProductList = [];
let tableVisible = false;
let isPinValidated = false;
let productMap = new Map();
let dropdownVisible = false;
let salesTableVisible = false;

async function getProducts() {
    try {
        const marketDataString = sessionStorage.getItem('marketData');
        if (!marketDataString) {
            console.error('Market data not found in sessionStorage.');
            return [];
        }

        const marketData = JSON.parse(marketDataString);
        const response = await fetch(`http://localhost:8080/market/products?id=${marketData.market_id}`);

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        const products = await response.json();
        return products;
    } catch (error) {
        console.error('Error fetching products:', error);
        return [];
    }
}

async function storagetable() {
    const tableContainer = document.getElementById('storge-table');
    const searchBarContainer = document.getElementById('searchBarContainer');

    if (tableVisible) {
        tableContainer.innerHTML = '';
        searchBarContainer.style.display = 'none';
        tableVisible = false;
    } else {
        const productsList = await getProducts();
        fullProductList = productsList;
        createStorageTable(productsList);
        searchBarContainer.style.display = 'block';
        tableVisible = true;
    }
}

function createStorageTable(productsList) {
    const tableContainer = document.getElementById('storge-table');
    tableContainer.innerHTML = '';

    const table = document.createElement('table');
    table.style.width = '100%';

    const header = table.insertRow();
    const headers = ["Product ID", "Category", "Brand", "Name", "Quantity", "Price", "Action"];
    for (let h of headers) {
        const th = document.createElement('th');
        th.innerText = h;
        header.appendChild(th);
    }

    for (let product of productsList) {
        const row = table.insertRow();

        row.insertCell().innerText = product.product_id;
        row.insertCell().innerText = product.category;
        row.insertCell().innerText = product.brand || 'N/A';
        row.insertCell().innerText = product.name;
        row.insertCell().innerText = product.quantity;
        row.insertCell().innerText = `$${product.price.toFixed(2)}`;

        const actionCell = row.insertCell();
        const btn = document.createElement('button');
        btn.innerText = 'View sale';

        btn.onclick = async function () {
            const marketDataString = sessionStorage.getItem('marketData');
            if (!marketDataString) {
                console.error('Market data not found in sessionStorage.');
                return;
            }

            const marketData = JSON.parse(marketDataString);
            const marketId = marketData.market_id;
            const productName = product.name;
            console.log(marketId)

            try {
                const response = await fetch('http://localhost:8080/sales/get-sale', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                    },
                    body: JSON.stringify({ productName, marketId }),
                });

                if (!response.ok) {
                    const errorText = await response.text();
                    throw new Error(`HTTP error! status: ${response.status}, details: ${errorText}`);
                }

                const saleData = await response.json();
                toggleSaleData(row, saleData);

            } catch (error) {
                console.error('Error fetching sale data:', error);
            }
        };

        actionCell.appendChild(btn);
    }

    tableContainer.appendChild(table);
}
function toggleSaleData(row, saleData) {
    const existingSaleRow = row.nextElementSibling;
    if (existingSaleRow && existingSaleRow.classList.contains('sale-data')) {
        row.parentNode.removeChild(existingSaleRow);
    } else {
        const saleRow = row.parentNode.insertRow(row.rowIndex + 1);
        saleRow.classList.add('sale-data');

        const saleTable = document.createElement('table');

        const saleHeader = saleTable.insertRow();
        const saleHeaders = ["Sale ID", "Product ID", "Category", "Name", "Brand", "Quantity", "Total"];
        for (let h of saleHeaders) {
            const th = document.createElement('th');
            th.innerText = h;
            saleHeader.appendChild(th);
        }

        const saleRowData = saleTable.insertRow();
        saleRowData.insertCell().innerText = saleData.sale_id;
        saleRowData.insertCell().innerText = saleData.product_id;
        saleRowData.insertCell().innerText = saleData.category;
        saleRowData.insertCell().innerText = saleData.name;
        saleRowData.insertCell().innerText = saleData.brand || 'N/A';
        saleRowData.insertCell().innerText = saleData.quantity;
        saleRowData.insertCell().innerText = `$${saleData.total.toFixed(2)}`;

        const saleCell = saleRow.insertCell();
        saleCell.colSpan = 7;
        saleCell.appendChild(saleTable);
    }
}

function storageSearchBar() {
    const searchInput = document.getElementById('searchBar').value.toLowerCase();
    const filteredProducts = fullProductList.filter(product =>
        product.name.toLowerCase().includes(searchInput)
    );
    createStorageTable(filteredProducts);
}

async function createProductsList() {
    const productsList = await getProducts(); // Assuming `getProducts()` fetches the product list
    fullProductList = productsList;

    const dropdown = document.getElementById('productDropdown');
    dropdown.innerHTML = ''; // Clear previous options

    productMap.clear(); // Clear the map to avoid stale data

    productsList.forEach((product) => {
        productMap.set(product.name, product.product_id);

        const option = document.createElement('option');
        option.value = product.name;
        option.innerText = product.name;

        dropdown.appendChild(option);
    });
}

// Toggle dropdown visibility
function toggleDropdownVisibility() {
    const dropdownContainer = document.getElementById('dropdownContainer');
    dropdownVisible = !dropdownVisible;
    dropdownContainer.style.display = dropdownVisible ? 'block' : 'none';
}

// Prepare dropdown for a specific action (requestOrder or sell)
async function prepareDropdown(action) {
    await createProductsList(); // Populate the dropdown
    toggleDropdownVisibility();

    const actionButton = document.getElementById('actionButton');
    actionButton.onclick = () => { // Dynamically set the action
        if (action === 'requestOrder') {
            requestOrder();
        } else if (action === 'sell') {
            sell();
        }
    };
}

// Utility function to get product and quantity
function getDropdownAndQuantityValues() {
    const dropdown = document.getElementById('productDropdown');
    const quantityField = document.getElementById('quantityInput');

    const selectedProductName = dropdown.value;
    const quantity = parseInt(quantityField.value);

    if (!selectedProductName) {
        alert('Please select a product.');
        return null;
    }

    if (!quantity || quantity <= 0) {
        alert('Please enter a valid quantity.');
        return null;
    }

    const productId = productMap.get(selectedProductName);
    return { productId, quantity };
}

// Request Order Function
async function requestOrder() {
    const marketDataString = sessionStorage.getItem('marketData');
    const marketData = marketDataString ? JSON.parse(marketDataString) : null;

    if (!marketData?.market_id) {
        alert('Market data is missing. Please log in again.');
        return;
    }

    const values = getDropdownAndQuantityValues();
    if (!values) return;

    const { productId, quantity } = values;

    try {
        const response = await fetch('http://localhost:8080/orders/requestOrder', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ productId, quantity, marketId: marketData.market_id }),
        });

        if (response.ok) {
            alert('Order submitted successfully!');
            toggleDropdownVisibility(); // Hide dropdown after submission
        } else {
            alert('Failed to submit order.');
        }
    } catch (error) {
        console.error('Error submitting order:', error);
        alert('Error submitting order. Please try again.');
    }
}

// Sell Function
async function sell() {
    const marketDataString = sessionStorage.getItem('marketData');
    const marketData = marketDataString ? JSON.parse(marketDataString) : null;

    if (!marketData?.market_id) {
        alert('Market data is missing. Please log in again.');
        return;
    }

    const values = getDropdownAndQuantityValues();
    if (!values) return;

    const { productId, quantity } = values;

    try {
        const response = await fetch('http://localhost:8080/market/sell', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ productId, quantity, marketId: marketData    .market_id }),
        });

        if (response.ok) {
            alert('Product sold successfully!');
            toggleDropdownVisibility(); // Hide dropdown after submission
        } else {
            alert('Failed to sell product.');
        }
    } catch (error) {
        console.error('Error selling product:', error);
        alert('Error selling product. Please try again.');
    }
}
async function fetchMarketSales() {
    try {
      const marketDataString = sessionStorage.getItem('marketData');
      if (!marketDataString) {
        alert('Market data missing. Please log in again.');
        return;
      }
  
      const marketData = JSON.parse(marketDataString);
      const marketId = marketData.market_id;
  
      if (!marketId) {
        alert('Invalid market ID.');
        return;
      }
  
      const [salesResponse, totalResponse] = await Promise.all([
        fetch(`http://localhost:8080/sales/market-sales?market_id=${marketId}`),
        fetch(`http://localhost:8080/sales/total-sales?market_id=${marketId}`)
      ]);
  
      if (!salesResponse.ok || !totalResponse.ok) {
        alert('Failed to fetch data from APIs.');
        return;
      }
  
      const salesData = await salesResponse.json();
      const totalSalesNumber = await totalResponse.json();
  
      renderSalesTable(salesData, totalSalesNumber.totalSales);
      toggleVisibility();
    } catch (error) {
      console.error('Error fetching market data:', error);
      alert('Error occurred while fetching data.');
    }
  }
  
  function renderSalesTable(salesData, totalSales) {
    const dynamicTableContainer = document.getElementById('dynamicTableContainer');
    const totalSalesSpan = document.getElementById('totalSales');
    
    dynamicTableContainer.innerHTML = '';
    totalSalesSpan.innerText = totalSales ? parseFloat(totalSales).toFixed(4) : '0.00';
    
    const table = document.createElement('table');
    table.style.width = '100%';
    table.style.borderCollapse = 'collapse';
  
    const thead = document.createElement('thead');
    const headerRow = document.createElement('tr');
    const headers = ['Sale ID', 'Product ID', 'Category', 'Name', 'Brand', 'Quantity', 'Total'];
    headers.forEach(headerText => {
      const th = document.createElement('th');
      th.innerText = headerText;
      headerRow.appendChild(th);
    });
    thead.appendChild(headerRow);
    table.appendChild(thead);
  
    const tbody = document.createElement('tbody');
    salesData.forEach(sale => {
      const row = document.createElement('tr');
      const cells = [
        sale.sale_id,
        sale.product_id,
        sale.category,
        sale.name,
        sale.brand,
        sale.quantity,
        parseFloat(sale.total).toFixed(2) // Ensure float is formatted
      ];
      cells.forEach(cellText => {
        const td = document.createElement('td');
        td.innerText = cellText;
        td.style.border = '1px solid black';
        td.style.padding = '8px';
        row.appendChild(td);
      });
      tbody.appendChild(row);
    });
  
    table.appendChild(tbody);
    dynamicTableContainer.appendChild(table);
  }
  
  function toggleVisibility() {
    const dynamicTableContainer = document.getElementById('dynamicTableContainer');
    const totalSalesHeader = document.getElementById('totalSalesHeader');
  
    salesTableVisible = !salesTableVisible;
  
    if (salesTableVisible) {
      dynamicTableContainer.style.display = 'block';
      totalSalesHeader.style.display = 'block';
    } else {
      dynamicTableContainer.style.display = 'none';
      totalSalesHeader.style.display = 'none';
    }
  }