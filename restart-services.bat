@echo off
echo ========================================
echo REDEMARRAGE DES SERVICES
echo ========================================
echo.

echo Redemarrage des services critiques...
docker-compose restart joboffer-service
docker-compose restart certifications-service
docker-compose restart portfolio-service
docker-compose restart training-pack-service
docker-compose restart communication-service
docker-compose restart avis-service
docker-compose restart training-service
docker-compose restart hackathon-service
docker-compose restart blog-service
docker-compose restart ticket-service
docker-compose restart validation-service
docker-compose restart payment-service
docker-compose restart postulation-service
docker-compose restart rewards

echo.
echo Attente de 30 secondes...
timeout /t 30 /nobreak

echo.
echo ========================================
echo TERMINE !
echo ========================================
echo.
echo Testez maintenant : http://localhost:4200
echo.
pause
