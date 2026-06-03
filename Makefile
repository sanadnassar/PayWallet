up:
	docker compose up -d --build

down:
	docker compose down

clean:
	docker compose down -v

attach:
	docker attach paywallet-app-1

logs:
	docker logs -f paywallet-app-1

test:
	mvn test