import { Component } from '@angular/core';
import { gsap } from 'gsap';
import { Container, Truck } from 'src/models/Dash';
@Component({
  selector: 'app-truck-animation',
  templateUrl: './truck-animation.component.html',
  styleUrl: './truck-animation.component.scss'
})
export class TruckAnimationComponent {
  containers: Container[] = [];
  trucks: Truck[] = [];
  
  // Variables pour contrôler l'animation
  animationInProgress = false;
  truck20ftPosition = 0;
  truck40ftPosition = 0;
  
  constructor() { }

  ngOnInit(): void {
    // this.containerService.getContainers().subscribe(containers => {
    //   this.containers = containers;
    // });
    
    // this.containerService.getTrucks().subscribe(trucks => {
    //   this.trucks = trucks;
    // });

    this.startDeparture();
  }

  // Méthode pour simuler le chargement des conteneurs
  loadContainers() {
    // Simuler le chargement de deux conteneurs de 20 pieds sur le premier camion
    const container1 = this.containers.find(c => c.type === '20ft' && c.status === 'waiting');
    const container2 = this.containers.find(c => c.id !== container1?.id && c.type === '20ft' && c.status === 'waiting');
    
    if (container1 && this.trucks[0]) {
      //this.containerService.loadContainerOnTruck(container1.id, this.trucks[0].id);
    }
    
    if (container2 && this.trucks[0]) {
      setTimeout(() => {
       // this.containerService.loadContainerOnTruck(container2.id, this.trucks[0].id);
      }, 1000);
    }
    
    // Simuler le chargement d'un conteneur de 40 pieds sur le deuxième camion
    const container3 = this.containers.find(c => c.type === '40ft' && c.status === 'waiting');
    
    if (container3 && this.trucks[1]) {
      setTimeout(() => {
       // this.containerService.loadContainerOnTruck(container3.id, this.trucks[1].id);
      }, 2000);
    }
  }

  // Méthode pour simuler le départ des camions
  startDeparture() {
    this.animationInProgress = true;
    
    // Départ du camion avec les conteneurs de 20 pieds
    const interval1 = setInterval(() => {
      this.truck20ftPosition += 2;
      if (this.truck20ftPosition >= 100) {
        clearInterval(interval1);
      }
    }, 100);
    
    // Départ du camion avec le conteneur de 40 pieds (avec un léger délai)
    setTimeout(() => {
      const interval2 = setInterval(() => {
        this.truck40ftPosition += 3;
        if (this.truck40ftPosition >= 100) {
          clearInterval(interval2);
          setTimeout(() => {
            this.resetAnimation();
          }, 100);
        }
      }, 100);
    }, 500);

    // Départ des camions dans le service
    if (this.trucks[0]) {
     // this.containerService.departTruck(this.trucks[0].id);
    }
    
    if (this.trucks[1]) {
      setTimeout(() => {
        //this.containerService.departTruck(this.trucks[1].id);
      }, 1500);
    }
  }

  // Réinitialiser l'animation
  resetAnimation() {
    this.animationInProgress = false;
    this.truck20ftPosition = 0;
    this.truck40ftPosition = 0;
  }
}
