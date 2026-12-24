package tools;

public class ComputerParts {

	SlotType type;
	int x;
	int y;
	int pno;

	enum SlotType {
		Cpu, Ram, Motherboard, Gpu, Power, Ssd, Case, FanCooler
	}

	public ComputerParts() {
		
	}
}
