document.addEventListener('DOMContentLoaded', async () => {
  await fetchMarketPage();
});

async function fetchMarketPage() {
  try {
      const requestBodyString = sessionStorage.getItem('marketData');
      if (!requestBodyString) {
          window.location.href = '../pages/404.html';
          return;
      }

      const requestBody = typeof requestBodyString === 'string' ? JSON.parse(requestBodyString) : requestBodyString;
      const response = await fetch('http://localhost:8080/authentication/market-page', {
          method: 'POST',
          headers: {
              'Content-Type': 'application/json',
          },
          body: JSON.stringify(requestBody),
      });

      if (!response.ok) {
          const errorText = await response.text();
          console.error('Error Response:', errorText);
          window.location.href = '../pages/404.html';
          return;
      }

      const data = await response.json();
      sessionStorage.setItem('marketData', JSON.stringify(data));
      document.getElementById('title').innerHTML = `${data.market_name} Market`;
      document.getElementById('name').innerHTML+= data.market_name;
      document.getElementById('city').innerHTML+= data.city;
      document.getElementById('id').innerHTML+= data.market_id;

      
  } catch (error) {
      console.error('Error:', error);
      const marketDataElement = document.getElementById('market-data');
      if (marketDataElement) {
          marketDataElement.innerText = `Error: ${error.message}`;
      }
  }
}
