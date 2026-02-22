let productsList = [];
let fullProductList = [];
let tableVisible = false; 
let isPinValidated = false;
let productMap = new Map();
let dropdownVisible = false; 
let salesTableVisible = false
let EmptableVisible = false; // Tracks if the table is visible
let employeesData = [];   // Caches employee data once fetched
async function getProducts() {
    try {
        const userDataString = sessionStorage.getItem('userData');
        if (!userDataString) {
            console.error('Market data not found in sessionStorage.');
            return [];
        }

        const userData = JSON.parse(userDataString);
        const response = await fetch(`http://localhost:8080/market/products?id=${userData.market_id}`);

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
    searchBarContainer.classList.toggle("d-none");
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
            const userDataString = sessionStorage.getItem('userData');
            if (!userDataString) {
                console.error('Market data not found in sessionStorage.');
                return;
            }

            const userData = JSON.parse(userDataString);
            const marketId = userData.market_id;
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
    const userDataString = sessionStorage.getItem('userData');
    const userData = userDataString ? JSON.parse(userDataString) : null;

    if (!userData?.market_id) {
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
            body: JSON.stringify({ productId, quantity, marketId: userData.market_id }),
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
    const userDataString = sessionStorage.getItem('userData');
    const userData = userDataString ? JSON.parse(userDataString) : null;

    if (!userData?.market_id) {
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
            body: JSON.stringify({ productId, quantity, marketId: userData    .market_id }),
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
      const userDataString = sessionStorage.getItem('userData');
      if (!userDataString) {
        alert('Market data missing. Please log in again.');
        return;
      }
  
      const userData = JSON.parse(userDataString);
      const marketId = userData.market_id;
  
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
    const dynamicTableContainer = document.getElementById('sales-table');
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
    const dynamicTableContainer = document.getElementById('sales-table');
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
        

  async function fetchEmployees() {
    const userDataString = sessionStorage.getItem('userData');
    if (!userDataString) {
        alert('User data not found in session storage.');
        return [];
    }

    // Parse the session storage data
    const userData = JSON.parse(userDataString);
    const market_id = userData.market_id;

    try {
        // Use template literals for URL interpolation
        const response = await fetch(`http://localhost:8080/market/market-employees-id?market_id=${market_id}`);
        
        if (!response.ok) {
            throw new Error(`HTTP error! Status: ${response.status}`);
        }

        const data = await response.json();
        return data;
    } catch (error) {
        console.error('Error fetching employees:', error);
        alert('Failed to fetch employee data. Please try again.');
        return [];
    }
}   
        function createEmployeesTable(data) {
            const table = document.getElementById('employees-table');
            table.innerHTML = ''; // Clear any existing content

            // Create table header
            const headerRow = document.createElement('tr');
            const headers = ['Employee ID', 'Name', 'Email', 'Birthday', 'Role'];
            headers.forEach(headerText => {
                const th = document.createElement('th');
                th.textContent = headerText;
                headerRow.appendChild(th);
            });
            table.appendChild(headerRow);

            // Create table rows
            data.forEach(employee => {
                const row = document.createElement('tr');

                const cells = [
                    employee.employee_id,
                    employee.employee_name,
                    employee.email,
                    employee.birthday,
                    employee.role
                ];

                cells.forEach(cellText => {
                    const td = document.createElement('td');
                    td.textContent = cellText;
                    row.appendChild(td);
                });

                table.appendChild(row);
            });
        }

        async function toggleEmployeesTable() {
            const tableContainer = document.getElementById('employee-container');
            const button = document.getElementById('fetchButton');
            
            if (EmptableVisible) {
                // Hide the table
                tableContainer.style.display = 'none';
                button.textContent = 'Show Employees';
            } else {
                // Fetch data only if not already cached
                if (employeesData.length === 0) {
                    employeesData = await fetchEmployees();
                }

                // Populate and show the table
                createEmployeesTable(employeesData);
                tableContainer.style.display = 'block';
                button.textContent = 'Hide Employees';
            }

            EmptableVisible = !EmptableVisible; // Toggle the visibility state //http://localhost:8080/salary/Salaries?marketId //toggle-salary sales-container
        }

        async function getSalariesRecords() {
            try {
                const userDataString = sessionStorage.getItem('userData');
                if (!userDataString) {
                    alert('Session expired. Please log in again.');
                    return;
                }
                const userData = JSON.parse(userDataString);
                const marketId = userData.market_id;
                const response = await fetch(`http://localhost:8080/salary/Salaries?marketId=${marketId}`, {
                    method: 'GET',
                });
                if (response.ok) {
                    return await response.json();
                } else {
                    alert('Failed to get salary records.');
                }
            } catch (error) {
                console.error('Error fetching salary records:', error);
            }
        }
        
        async function updateSalary(employeeId, newSalary) {
            try {
                const response = await fetch(`http://localhost:8080/salary/Salary?empId=${employeeId}&salary=${newSalary}`, {
                    method: 'GET',
                });
                if (response.ok) {
                    alert('Salary updated successfully');
                    return await response.json();
                } else {
                    alert('Failed to update salary.');
                }
            } catch (error) {
                console.error('Error updating salary:', error);
            }
        }
        
        async function updateBonus(employeeId, newBonus) {
            try {
                const response = await fetch(`http://localhost:8080/salary/Bonus?empId=${employeeId}&bonus=${newBonus}`, {
                    method: 'GET',
                });
                if (response.ok) {
                    alert('Bonus updated successfully');
                    return await response.json();
                } else {
                    alert('Failed to update bonus.');
                }
            } catch (error) {
                console.error('Error updating bonus:', error);
            }
        }
        
        async function updateDeduction(employeeId, newDeduction) {
            try {
                const response = await fetch(`http://localhost:8080/salary/deduction?empId=${employeeId}&deduction=${newDeduction}`, {
                    method: 'GET',
                });
                if (response.ok) {
                    alert('Deduction updated successfully');
                    return await response.json();
                } else {
                    alert('Failed to update deduction.');
                }
            } catch (error) {
                console.error('Error updating deduction:', error);
            }
        }
        
        document.getElementById('toggle-salary').addEventListener('click', async function() {
            const tableContainer = document.getElementById('salary-container');
            const button = document.getElementById('toggle-salary');
            
            if (tableContainer.style.display === 'none' || tableContainer.style.display === '') {
                // Fetch data and populate the table
                const salaryData = await getSalariesRecords();
                if (salaryData) {
                    // Create a table dynamically
                    let table = document.createElement('table');
                    table.border = '1';
                    table.innerHTML = `
                        <thead>
                            <tr>
                                <th>Employee ID</th>
                                <th>Name</th>
                                <th>Salary</th>
                                <th>Bonus</th>
                                <th>Deduction</th>
                                <th>Total Salary</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody></tbody>
                    `;
                    
                    // Populate table rows
                    const tbody = table.querySelector('tbody');
                    salaryData.forEach(record => {
                        const row = document.createElement('tr');
                        row.innerHTML = `
                            <td>${record.employeeId}</td>
                            <td>${record.name}</td>
                            <td id="salary-${record.employeeId}">${record.salary}</td>
                            <td id="bonus-${record.employeeId}">${record.bonus}</td>
                            <td id="deduction-${record.employeeId}">${record.deduction}</td>
                            <td>${record.totalSalary}</td>
                            <td id="actions-${record.employeeId}">
                                <button onclick="editValue('salary', ${record.employeeId}, ${record.salary})">Edit Salary</button>
                                <button onclick="editValue('bonus', ${record.employeeId}, ${record.bonus})">Edit Bonus</button>
                                <button onclick="editValue('deduction', ${record.employeeId}, ${record.deduction})">Edit Deduction</button>
                            </td>
                        `;
                        tbody.appendChild(row);
                    });
                    
                    // Insert the table into the container and display it
                    tableContainer.innerHTML = ''; // Clear any previous content
                    tableContainer.appendChild(table);
                }
                tableContainer.style.display = 'block';
                button.textContent = 'Hide Salary Records';
            } else {
                tableContainer.style.display = 'none';
                button.textContent = 'Show Salary Records';
            }
        });
        
        function editValue(field, employeeId, currentValue) {
            // Create an input field to allow the user to edit the value
            const input = document.createElement('input');
            input.type = 'number';
            input.value = currentValue;
            input.id = `${field}-input-${employeeId}`;
        
            // Check if the field element exists before accessing it
            const fieldElement = document.getElementById(`${field}-${employeeId}`);
            if (fieldElement) {
                // Replace the current value with the input field
                fieldElement.innerHTML = '';
                fieldElement.appendChild(input);
        
                // Replace the Edit button with Save and Cancel buttons for the operation
                const saveButton = document.createElement('button');
                saveButton.textContent = 'Save';
                saveButton.onclick = () => saveEdit(field, employeeId, input.value);
        
                const cancelButton = document.createElement('button');
                cancelButton.textContent = 'Cancel';
                cancelButton.onclick = () => cancelEdit(employeeId);
        
                const actionsCell = document.getElementById(`actions-${employeeId}`);
                actionsCell.innerHTML = ''; // Clear existing buttons
                actionsCell.appendChild(saveButton);
                actionsCell.appendChild(cancelButton);
            } else {
                console.error(`Element with id ${field}-${employeeId} not found.`);
            }
        }
        
        function saveEdit(field, employeeId, newValue) {
            if (newValue && !isNaN(newValue)) {
                // Update the value based on which field is being edited
                if (field === 'salary') {
                    updateSalary(employeeId, parseFloat(newValue));
                } else if (field === 'bonus') {
                    updateBonus(employeeId, parseFloat(newValue));
                } else if (field === 'deduction') {
                    updateDeduction(employeeId, parseFloat(newValue));
                }
        
                // Re-render the table with updated values
                renderTable();
            } else {
                alert('Invalid input');
            }
        }
        
        function cancelEdit(employeeId) {
            // Reset the value to the original value in the table
            renderTable();
        }
        
        function renderTable() {
            // Fetch the latest salary data
            const tableContainer = document.getElementById('salary-container');
            getSalariesRecords().then(data => {
                let table = document.createElement('table');
                table.border = '1';
                table.innerHTML = `
                    <thead>
                        <tr>
                            <th>Employee ID</th>
                            <th>Name</th>
                            <th>Salary</th>
                            <th>Bonus</th>
                            <th>Deduction</th>
                            <th>Total Salary</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody></tbody>
                `;
                
                const tbody = table.querySelector('tbody');
                data.forEach(record => {
                    const row = document.createElement('tr');
                    row.innerHTML = `
                        <td>${record.employeeId}</td>
                        <td>${record.name}</td>
                        <td id="salary-${record.employeeId}">${record.salary}</td>
                        <td id="bonus-${record.employeeId}">${record.bonus}</td>
                        <td id="deduction-${record.employeeId}">${record.deduction}</td>
                        <td>${record.totalSalary}</td>
                        <td id="actions-${record.employeeId}">
                            <button onclick="editValue('salary', ${record.employeeId}, ${record.salary})">Edit Salary</button>
                            <button onclick="editValue('bonus', ${record.employeeId}, ${record.bonus})">Edit Bonus</button>
                            <button onclick="editValue('deduction', ${record.employeeId}, ${record.deduction})">Edit Deduction</button>
                        </td>
                    `;
                    tbody.appendChild(row);
                });
                
                tableContainer.innerHTML = '';
                tableContainer.appendChild(table);
            });
        }
        